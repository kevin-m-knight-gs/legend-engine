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

package org.finos.legend.engine.ide.api.execution.go;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class TestGoRun
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @Test
    public void printedTextIsSentAsUtf8() throws Exception
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream stream = new GoRun.JSONPrintStream(bytes))
        {
            stream.print(NON_ASCII);
        }

        JSONObject response = (JSONObject) new JSONParser().parse("{\"text\":\"" + new String(bytes.toByteArray(), StandardCharsets.UTF_8) + "\"}");
        Assertions.assertEquals(NON_ASCII, response.get("text"));
    }
}
