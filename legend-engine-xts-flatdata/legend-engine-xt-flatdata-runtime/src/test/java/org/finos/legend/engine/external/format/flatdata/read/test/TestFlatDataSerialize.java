// Copyright 2021 Goldman Sachs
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

package org.finos.legend.engine.external.format.flatdata.read.test;

import org.finos.legend.engine.external.format.flatdata.FlatDataContext;
import org.finos.legend.engine.external.format.flatdata.read.fixtures.WritePerson;
import org.finos.legend.engine.external.format.flatdata.write.FlatDataWriter;
import org.finos.legend.engine.external.format.test.fixture.app.meta.external.format.shared.executionPlan.tests.model.firm.Person;
import org.finos.legend.engine.external.format.test.fixture.plan.node.meta_external_format_shared_executionPlan_tests_model_firm_Person_Impl;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Objects;
import java.util.stream.Stream;

public class TestFlatDataSerialize
{
    // an accented letter, which UTF-8 and one-byte charsets encode differently, and a letter one-byte charsets cannot encode
    private static final String NON_ASCII = new String(Character.toChars(0xE9)) + new String(Character.toChars(0x10000));

    @Test
    public void testSerializePeopleCsv()
    {
        meta_external_format_shared_executionPlan_tests_model_firm_Person_Impl jason = new meta_external_format_shared_executionPlan_tests_model_firm_Person_Impl();
        jason._firstNameAdd("Jason");
        jason._lastNameAdd("Schlichting");
        jason._dateOfBirthAdd(LocalDate.of(1968, 3, 5));
        jason._isAliveAdd(true);
        jason._heightInMetersAdd(1.82);

        meta_external_format_shared_executionPlan_tests_model_firm_Person_Impl nancy = new meta_external_format_shared_executionPlan_tests_model_firm_Person_Impl();
        nancy._firstNameAdd("Nancy");
        nancy._lastNameAdd("Fraher");
        nancy._dateOfBirthAdd(LocalDate.of(1970, 12, 13));
        nancy._isAliveAdd(false);
        nancy._heightInMetersAdd(1.71);

        Stream<Person> people = Stream.of(jason, nancy);
        FlatDataContext<Person> context = new WritePerson().createContext();
        FlatDataWriter<Person> serializer = new FlatDataWriter<>(context, people);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        serializer.writeData(stream);

        String expected = resourceAsString("queries/peopleWithExactHeadings.csv");
        Assert.assertEquals(normalizeLineBreaks(expected), normalizeLineBreaks(new String(stream.toByteArray(), StandardCharsets.UTF_8)));
    }

    @Test
    public void testSerializeNonAsciiText() throws Exception
    {
        meta_external_format_shared_executionPlan_tests_model_firm_Person_Impl person = new meta_external_format_shared_executionPlan_tests_model_firm_Person_Impl();
        person._firstNameAdd(NON_ASCII);
        person._lastNameAdd("Schlichting");
        person._dateOfBirthAdd(LocalDate.of(1968, 3, 5));
        person._isAliveAdd(true);
        person._heightInMetersAdd(1.82);

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        new FlatDataWriter<>(new WritePerson().createContext(), Stream.<Person>of(person)).writeData(stream);

        String[] lines = stream.toString("UTF-8").split("\\R");
        Assert.assertEquals(2, lines.length);
        Assert.assertTrue(lines[1], lines[1].startsWith(NON_ASCII + ",Schlichting,"));
    }

    private String resourceAsString(String path)
    {
        try
        {
            return new String(Files.readAllBytes(Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource(path), "Failed to get resource " + path).toURI())), StandardCharsets.UTF_8);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private String normalizeLineBreaks(String string)
    {
        return string.replaceAll("\\R", "\n");
    }
}
