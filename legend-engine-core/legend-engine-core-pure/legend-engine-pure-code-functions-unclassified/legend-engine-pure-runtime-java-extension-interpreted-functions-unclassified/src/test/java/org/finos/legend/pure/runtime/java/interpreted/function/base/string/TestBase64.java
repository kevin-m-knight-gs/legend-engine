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

package org.finos.legend.pure.runtime.java.interpreted.function.base.string;

import org.finos.legend.pure.m3.tests.AbstractPureTestWithCoreCompiled;
import org.finos.legend.pure.runtime.java.interpreted.FunctionExecutionInterpreted;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class TestBase64 extends AbstractPureTestWithCoreCompiled
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @BeforeClass
    public static void setUp()
    {
        setUpRuntime(new FunctionExecutionInterpreted());
    }

    @After
    public void cleanRuntime()
    {
        runtime.delete("fromString.pure");
        runtime.compile();
    }

    @Test
    public void testNonAsciiText()
    {
        String encoded = Base64.getEncoder().encodeToString(NON_ASCII.getBytes(StandardCharsets.UTF_8));
        compileTestSource("fromString.pure",
                "function test():Boolean[1]\n" +
                        "{\n" +
                        "   assertEquals('" + encoded + "', '" + NON_ASCII + "'->meta::pure::functions::string::encodeBase64());\n" +
                        "   assertEquals('" + NON_ASCII + "', '" + encoded + "'->meta::pure::functions::string::decodeBase64());\n" +
                        "}\n");
        execute("test():Boolean[1]");
    }
}
