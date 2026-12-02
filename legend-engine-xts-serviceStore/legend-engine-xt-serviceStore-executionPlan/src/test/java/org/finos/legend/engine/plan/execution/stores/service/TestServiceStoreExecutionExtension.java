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

package org.finos.legend.engine.plan.execution.stores.service;

import org.eclipse.collections.api.block.function.Function;
import org.finos.legend.engine.shared.core.identity.Credential;
import org.finos.legend.engine.shared.core.identity.credential.PlaintextUserPasswordCredential;
import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class TestServiceStoreExecutionExtension
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @Test
    public void testNonAsciiUserAndPassword()
    {
        Credential credential = new PlaintextUserPasswordCredential("user" + NON_ASCII, "password" + NON_ASCII);
        Function<Credential, String> consumer = new ServiceStoreExecutionExtension().getExtraCredentialConsumers().get(0);
        byte[] decoded = Base64.getDecoder().decode(consumer.valueOf(credential));
        Assert.assertEquals("user" + NON_ASCII + ":password" + NON_ASCII, new String(decoded, StandardCharsets.UTF_8));
    }
}
