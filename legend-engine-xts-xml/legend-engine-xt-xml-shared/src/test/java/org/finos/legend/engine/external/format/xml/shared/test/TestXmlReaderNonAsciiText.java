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

package org.finos.legend.engine.external.format.xml.shared.test;

import org.finos.legend.engine.external.format.xml.shared.XmlReader;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class TestXmlReaderNonAsciiText
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @Test
    public void testNonAsciiText()
    {
        byte[] xml = ("<a>" + NON_ASCII + "</a>").getBytes(StandardCharsets.UTF_8);
        Assert.assertEquals(NON_ASCII, readText(XmlReader.newReader(new ByteArrayInputStream(xml))));
        Assert.assertEquals(NON_ASCII, readText(XmlReader.newReader(new ByteArrayInputStream(xml), "test")));
    }

    private static String readText(XmlReader reader)
    {
        reader.nextTag();
        return reader.getElementText();
    }
}
