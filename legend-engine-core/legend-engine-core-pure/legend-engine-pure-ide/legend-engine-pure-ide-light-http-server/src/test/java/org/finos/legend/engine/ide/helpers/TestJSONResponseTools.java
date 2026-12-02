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

package org.finos.legend.engine.ide.helpers;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;

public class TestJSONResponseTools
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @Test
    public void errorMessageIsSentAsUtf8() throws Exception
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        JSONResponseTools.sendJSONErrorResponse(responseTo(bytes), 500, new RuntimeException(NON_ASCII), false);

        JSONObject error = (JSONObject) new JSONParser().parse(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
        Assertions.assertEquals(NON_ASCII, error.get("message"));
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
        return (HttpServletResponse) Proxy.newProxyInstance(TestJSONResponseTools.class.getClassLoader(), new Class<?>[]{HttpServletResponse.class}, (proxy, method, args) -> "getOutputStream".equals(method.getName()) ? stream : null);
    }
}
