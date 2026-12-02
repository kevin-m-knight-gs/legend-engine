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

package org.finos.legend.engine.plan.execution.stores.elasticsearch.v7.http;

import org.apache.http.client.methods.HttpPost;
import org.finos.legend.engine.protocol.store.elasticsearch.v7.specification.LiteralOrExpression;
import org.finos.legend.engine.protocol.store.elasticsearch.v7.specification.global.bulk.BulkRequest;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;

public class TestElasticsearchV7RequestToHttpRequestVisitor
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @Test
    public void testNonAsciiTextInBulkRequest() throws IOException
    {
        BulkRequest request = new BulkRequest();
        request.operations = Arrays.asList(
                LiteralOrExpression.literal(Collections.singletonMap("_pure_protocol_type", "createOperation")),
                Collections.singletonMap("name", NON_ASCII));

        HttpPost post = (HttpPost) new ElasticsearchV7RequestToHttpRequestVisitor(URI.create("http://localhost:9200")).visit(request);

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        post.getEntity().writeTo(stream);
        String body = stream.toString("UTF-8");
        Assert.assertTrue(body, body.contains("{\"name\":\"" + NON_ASCII + "\"}"));
        Assert.assertEquals(body, post.getEntity().toString());
    }
}
