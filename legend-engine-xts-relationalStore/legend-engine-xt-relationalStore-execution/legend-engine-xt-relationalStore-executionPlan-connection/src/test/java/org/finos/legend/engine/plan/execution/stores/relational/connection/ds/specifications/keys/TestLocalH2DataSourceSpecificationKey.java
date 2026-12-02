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

package org.finos.legend.engine.plan.execution.stores.relational.connection.ds.specifications.keys;

import org.junit.Assert;
import org.junit.Test;

import java.util.Collections;

public class TestLocalH2DataSourceSpecificationKey
{
    /**
     * The short id is part of the name of a connection pool, so keys for different SQL must have different short ids. The
     * SQL differs only in letters that a one-byte charset cannot encode, and so writes as question marks.
     */
    @Test
    public void testShortIdWithNonAsciiSql()
    {
        Assert.assertNotEquals(newKey(0x10000).shortId(), newKey(0x10001).shortId());
        Assert.assertEquals(newKey(0x10000).shortId(), newKey(0x10000).shortId());
    }

    private static LocalH2DataSourceSpecificationKey newKey(int letter)
    {
        return new LocalH2DataSourceSpecificationKey(Collections.singletonList("insert into T values ('" + new String(Character.toChars(letter)) + "')"));
    }
}
