// Copyright 2026 Goldman Sachs
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package org.finos.legend.engine.ide.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;
import org.eclipse.collections.api.factory.Lists;
import org.finos.legend.engine.ide.SourceLocationConfiguration;
import org.finos.legend.engine.ide.session.PureSession;
import org.finos.legend.pure.m3.serialization.filesystem.repository.CodeRepositoryProviderHelper;
import org.finos.legend.pure.m3.serialization.filesystem.usercodestorage.CodeStorageNode;
import org.finos.legend.pure.m3.serialization.filesystem.usercodestorage.CodeStorageNodeStatus;
import org.finos.legend.pure.m3.serialization.filesystem.usercodestorage.MutableRepositoryCodeStorage;
import org.finos.legend.pure.m3.serialization.filesystem.usercodestorage.classpath.ClassLoaderCodeStorage;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class TestFileManagement
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @TempDir
    Path directory;

    @Test
    public void fileContentIsReadAndSentAsUtf8() throws Exception
    {
        String code = "// " + NON_ASCII + "\n";
        FileManagement fileManagement = new FileManagement(newSession("getContentAsBytes", code.getBytes(StandardCharsets.UTF_8)));

        JSONObject file = (JSONObject) new JSONParser().parse(body(fileManagement.fileAsJson("folder/file.pure")));

        Assertions.assertEquals(code, file.get("content"));
    }

    @Test
    public void directoryListingIsSentWholeAsUtf8() throws Exception
    {
        String name = NON_ASCII + ".pure";
        FileManagement fileManagement = new FileManagement(newSession("getFiles", Lists.mutable.with(newFile(name))));

        JSONArray files = (JSONArray) new JSONParser().parse(body(fileManagement.dir(stub(HttpServletRequest.class, "getParameter", "/folder"), stub(HttpServletResponse.class, null, null))));

        Assertions.assertEquals(1, files.size());
        Assertions.assertEquals(name, ((JSONObject) files.get(0)).get("text"));
    }

    /**
     * A session whose code storage returns the given value from the named method.
     */
    private PureSession newSession(String methodName, Object value)
    {
        SourceLocationConfiguration configuration = new SourceLocationConfiguration();
        configuration.welcomeFileDirectory = this.directory.toString();
        return new PureSession(configuration, false, Lists.mutable.with(new ClassLoaderCodeStorage(CodeRepositoryProviderHelper.findPlatformCodeRepository())))
        {
            @Override
            public MutableRepositoryCodeStorage getCodeStorage()
            {
                return stub(MutableRepositoryCodeStorage.class, methodName, value);
            }
        };
    }

    private static String body(Response response) throws Exception
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ((StreamingOutput) response.getEntity()).write(bytes);
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static CodeStorageNode newFile(String name)
    {
        return new CodeStorageNode()
        {
            @Override
            public boolean isDirectory()
            {
                return false;
            }

            @Override
            public String getName()
            {
                return name;
            }

            @Override
            public String getPath()
            {
                return "/folder/" + name;
            }

            @Override
            public CodeStorageNodeStatus getStatus()
            {
                return CodeStorageNodeStatus.NORMAL;
            }
        };
    }

    /**
     * An instance of the interface whose named method returns the given value and whose other methods return null.
     */
    private static <T> T stub(Class<T> type, String methodName, Object value)
    {
        return type.cast(Proxy.newProxyInstance(TestFileManagement.class.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> method.getName().equals(methodName) ? value : null));
    }
}
