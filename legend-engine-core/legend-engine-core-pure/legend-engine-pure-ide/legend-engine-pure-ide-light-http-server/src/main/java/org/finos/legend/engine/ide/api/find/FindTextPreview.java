// Copyright 2022 Goldman Sachs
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

package org.finos.legend.engine.ide.api.find;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.eclipse.collections.api.RichIterable;
import org.finos.legend.engine.ide.session.PureSession;
import org.finos.legend.pure.m3.serialization.runtime.SourceCoordinates;
import org.json.simple.JSONValue;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "Find")
@Path("/")
public class FindTextPreview
{
    private final PureSession session;

    public FindTextPreview(PureSession session)
    {
        this.session = session;
    }

    @POST
    @Path("getTextSearchPreview")
    public Response getTextPreview(@Context HttpServletRequest request, List<SourceCoordinates> coordinates, @Context HttpServletResponse response) throws IOException
    {
        return Response.ok((StreamingOutput) outputStream ->
        {
            try
            {
                response.setContentType("application/json");
                writeResultsJSON(outputStream, session.getPureRuntime().getSourceRegistry().getPreviewTextWithCoordinates(coordinates));
            }
            catch (IOException | RuntimeException | Error e)
            {
                throw e;
            }
        }).build();
    }

    private void writeResultsJSON(OutputStream stream, RichIterable<SourceCoordinates> results) throws IOException
    {
        stream.write("[".getBytes(StandardCharsets.UTF_8));
        if (results.notEmpty())
        {
            boolean firstSC = true;
            for (SourceCoordinates sourceCoordinates : results)
            {
                if (firstSC)
                {
                    firstSC = false;
                }
                else
                {
                    stream.write(",".getBytes(StandardCharsets.UTF_8));
                }
                writeSourceCoordinatesJSON(stream, sourceCoordinates);
            }
        }
        stream.write("]".getBytes(StandardCharsets.UTF_8));
    }

    private void writeSourceCoordinatesJSON(OutputStream stream, SourceCoordinates sourceCoordinates) throws IOException
    {
        stream.write("{\"sourceId\":\"".getBytes(StandardCharsets.UTF_8));
        stream.write(sourceCoordinates.getSourceId().getBytes(StandardCharsets.UTF_8));
        stream.write("\",\"startLine\":".getBytes(StandardCharsets.UTF_8));
        stream.write(Integer.toString(sourceCoordinates.getStartLine()).getBytes(StandardCharsets.UTF_8));
        stream.write(",\"startColumn\":".getBytes(StandardCharsets.UTF_8));
        stream.write(Integer.toString(sourceCoordinates.getStartColumn()).getBytes(StandardCharsets.UTF_8));
        stream.write(",\"endLine\":".getBytes(StandardCharsets.UTF_8));
        stream.write(Integer.toString(sourceCoordinates.getEndLine()).getBytes(StandardCharsets.UTF_8));
        stream.write(",\"endColumn\":".getBytes(StandardCharsets.UTF_8));
        stream.write(Integer.toString(sourceCoordinates.getEndColumn()).getBytes(StandardCharsets.UTF_8));
        if (sourceCoordinates.getPreview() != null)
        {
            stream.write(",\"preview\":".getBytes(StandardCharsets.UTF_8));
            writePreviewJSON(stream, sourceCoordinates.getPreview());
        }
        stream.write("}".getBytes(StandardCharsets.UTF_8));
    }

    private void writePreviewJSON(OutputStream stream, SourceCoordinates.Preview preview) throws IOException
    {
        stream.write("{\"before\":\"".getBytes(StandardCharsets.UTF_8));
        stream.write(JSONValue.escape(preview.getBeforeText()).getBytes(StandardCharsets.UTF_8));
        stream.write("\",\"found\":\"".getBytes(StandardCharsets.UTF_8));
        stream.write(JSONValue.escape(preview.getFoundText()).getBytes(StandardCharsets.UTF_8));
        stream.write("\",\"after\":\"".getBytes(StandardCharsets.UTF_8));
        stream.write(JSONValue.escape(preview.getAfterText()).getBytes(StandardCharsets.UTF_8));
        stream.write("\"}".getBytes(StandardCharsets.UTF_8));
    }
}
