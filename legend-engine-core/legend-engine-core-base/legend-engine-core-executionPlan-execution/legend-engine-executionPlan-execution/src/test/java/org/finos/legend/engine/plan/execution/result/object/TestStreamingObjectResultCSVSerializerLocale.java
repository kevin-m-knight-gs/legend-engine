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

package org.finos.legend.engine.plan.execution.result.object;

import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.tuple.Tuples;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class TestStreamingObjectResultCSVSerializerLocale
{
    @Test
    public void testPropertyStartingWithIWithTurkishDefaultLocale() throws IOException
    {
        // In Turkish, i uppercases to a dotted capital I, and I lowercases to a dotless i
        Locale defaultLocale = Locale.getDefault();
        Locale displayLocale = Locale.getDefault(Locale.Category.DISPLAY);
        Locale formatLocale = Locale.getDefault(Locale.Category.FORMAT);
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try
        {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            new StreamingObjectResultCSVSerializer(new StreamingObjectResult<>(Stream.of(new Identified())), false)
            {
                @Override
                public List<Pair<String, String>> getHeaderColumnsAndTypes()
                {
                    return Lists.mutable.with(Tuples.pair("id", "String"));
                }
            }.stream(stream);
            Assert.assertTrue(stream.toString("UTF-8").contains("identifier1"));
        }
        finally
        {
            Locale.setDefault(defaultLocale);
            Locale.setDefault(Locale.Category.DISPLAY, displayLocale);
            Locale.setDefault(Locale.Category.FORMAT, formatLocale);
        }
    }

    public static class Identified
    {
        public String getId()
        {
            return "identifier1";
        }
    }
}
