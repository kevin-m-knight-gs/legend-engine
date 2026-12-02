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

package org.finos.legend.engine.plan.execution.result;

import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.tuple.Tuples;
import org.finos.legend.engine.plan.execution.result.builder.tds.TDSBuilder;
import org.finos.legend.engine.plan.execution.result.object.StreamingObjectResult;
import org.finos.legend.engine.plan.execution.result.object.StreamingObjectResultCSVSerializer;
import org.finos.legend.engine.plan.execution.result.serialization.SerializationFormat;
import org.finos.legend.engine.protocol.pure.v1.model.executionPlan.result.TDSColumn;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

public class TestNonAsciiTextInCSV
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @Test
    public void testTDSResult() throws IOException
    {
        TDSResult result = new TDSResult(
                Stream.<Object[]>of(new Object[]{"a" + NON_ASCII}),
                new TDSBuilder(Lists.mutable.with(new TDSColumn("name", "String"))),
                Lists.mutable.empty(),
                null);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        result.getSerializer(SerializationFormat.CSV).stream(stream);
        Assert.assertEquals("name\r\na" + NON_ASCII + "\r\n", stream.toString("UTF-8"));
    }

    @Test
    public void testStreamingObjectResult() throws IOException
    {
        StreamingObjectResult<Named> result = new StreamingObjectResult<>(Stream.of(new Named()));
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        new StreamingObjectResultCSVSerializer(result, false)
        {
            @Override
            public List<Pair<String, String>> getHeaderColumnsAndTypes()
            {
                return Lists.mutable.with(Tuples.pair("name", "String"));
            }
        }.stream(stream);
        String output = stream.toString("UTF-8");
        Assert.assertTrue(output, output.contains(NON_ASCII));
    }

    public static class Named
    {
        public String getName()
        {
            return NON_ASCII;
        }
    }
}
