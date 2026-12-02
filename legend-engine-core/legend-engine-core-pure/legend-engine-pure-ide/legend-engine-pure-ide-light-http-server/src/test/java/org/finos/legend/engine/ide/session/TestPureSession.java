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

package org.finos.legend.engine.ide.session;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.eclipse.collections.api.factory.Lists;
import org.finos.legend.engine.ide.SourceLocationConfiguration;
import org.finos.legend.pure.m3.serialization.filesystem.repository.CodeRepositoryProviderHelper;
import org.finos.legend.pure.m3.serialization.filesystem.usercodestorage.classpath.ClassLoaderCodeStorage;
import org.finos.legend.pure.m3.serialization.filesystem.usercodestorage.welcome.WelcomeCodeStorage;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestPureSession
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @TempDir
    Path directory;

    @Test
    public void savedCodeIsReadAsUtf8() throws Exception
    {
        SourceLocationConfiguration configuration = new SourceLocationConfiguration();
        configuration.welcomeFileDirectory = this.directory.toString();
        Files.write(this.directory.resolve(WelcomeCodeStorage.WELCOME_FILE_NAME), new byte[0]);
        PureSession session = new PureSession(configuration, false, Lists.mutable.with(new ClassLoaderCodeStorage(CodeRepositoryProviderHelper.findPlatformCodeRepository())));

        session.getPureRuntime().initialize();

        String code = "// " + NON_ASCII + "\n";
        String body = "{\"openFiles\":[{\"path\":\"" + WelcomeCodeStorage.WELCOME_FILE_PATH + "\",\"code\":\"" + JSONObject.escape(code) + "\"}]}";
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        session.saveFiles(requestWithBody(body), responseTo(errors));

        Assertions.assertEquals("", new String(errors.toByteArray(), StandardCharsets.UTF_8));
        Assertions.assertEquals(code, session.getPureRuntime().getSourceById(WelcomeCodeStorage.WELCOME_FILE_PATH).getContent());
        Assertions.assertEquals(code, new String(Files.readAllBytes(this.directory.resolve(WelcomeCodeStorage.WELCOME_FILE_NAME)), StandardCharsets.UTF_8));
    }

    private static HttpServletRequest requestWithBody(String body)
    {
        ByteArrayInputStream bytes = new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8));
        ServletInputStream stream = new ServletInputStream()
        {
            @Override
            public int read()
            {
                return bytes.read();
            }

            @Override
            public boolean isFinished()
            {
                return bytes.available() == 0;
            }

            @Override
            public boolean isReady()
            {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener)
            {
                throw new UnsupportedOperationException();
            }
        };
        return (HttpServletRequest) Proxy.newProxyInstance(TestPureSession.class.getClassLoader(), new Class<?>[]{HttpServletRequest.class}, (proxy, method, args) ->
        {
            if ("getInputStream".equals(method.getName()))
            {
                return stream;
            }
            throw new UnsupportedOperationException(method.getName());
        });
    }

    private static HttpServletResponse responseTo(ByteArrayOutputStream bytes)
    {
        ServletOutputStream stream = new ServletOutputStream()
        {
            @Override
            public void write(int b)
            {
                bytes.write(b);
            }

            @Override
            public boolean isReady()
            {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener writeListener)
            {
                throw new UnsupportedOperationException();
            }
        };
        return (HttpServletResponse) Proxy.newProxyInstance(TestPureSession.class.getClassLoader(), new Class<?>[]{HttpServletResponse.class}, (proxy, method, args) -> "getOutputStream".equals(method.getName()) ? stream : null);
    }
}
