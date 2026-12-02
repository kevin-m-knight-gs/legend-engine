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

package org.finos.legend.engine.service.post.validation.runner;

import org.finos.legend.engine.plan.execution.result.object.StreamingObjectResult;
import org.finos.legend.engine.plan.execution.result.serialization.SerializationFormat;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.stream.Stream;

public class TestPostValidationAssertionStreamingOutput
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @Test
    public void testNonAsciiText() throws IOException
    {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        new PostValidationAssertionStreamingOutput("id" + NON_ASCII, "message" + NON_ASCII, new StreamingObjectResult<>(Stream.empty()), SerializationFormat.DEFAULT).write(stream);
        String output = stream.toString("UTF-8");
        Assert.assertTrue(output, output.startsWith("{\"id\": \"id" + NON_ASCII + "\", \"message\": \"message" + NON_ASCII + "\", \"violations\": "));
    }
}
