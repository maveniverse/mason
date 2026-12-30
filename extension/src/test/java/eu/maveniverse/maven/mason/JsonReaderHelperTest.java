/*******************************************************************************
 * Copyright (c) 2025 Guillaume Nodet
 *
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which accompanies this
 * distribution and is available at:
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package eu.maveniverse.maven.mason;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class JsonReaderHelperTest {

    @Test
    void oldCoordinateOrderIsRejected() throws Exception {
        for (String old : new String[] {
            "g:a:3.9.0:jar", "g:a:3.9.0:jar@provided", "g:a:3.9.0:test-jar:tests@test", "g:a:${maven.version}:jar"
        }) {
            IOException e = assertThrows(IOException.class, () -> parse(old), old);
            assertTrue(e.getMessage().contains("version comes last"), e.getMessage());
        }
    }

    @Test
    void currentCoordinateOrderIsAccepted() throws Exception {
        // groupId, artifactId, scope, version, type, classifier, optional
        assertArrayEquals(new String[] {"g", "a", "test", "3.9.0", null, null, null}, parse("g:a:3.9.0@test"));
        assertArrayEquals(new String[] {"g", "a", null, "${v}", null, null, null}, parse("g:a:${v}"));
        assertArrayEquals(new String[] {"g", "a", null, "3.9.0", "jar", null, null}, parse("g:a:jar:3.9.0"));
        assertArrayEquals(new String[] {"g", "a", null, "${v}", "jar", null, null}, parse("g:a:jar:${v}"));
        assertArrayEquals(
                new String[] {"g", "a", "test", "3.9.0", "test-jar", "tests", null},
                parse("g:a:test-jar:tests:3.9.0@test"));
    }

    private static String[] parse(String coordinates) throws IOException {
        try (JsonParser parser = new JsonFactory().createParser("{}")) {
            return JsonReaderHelper.parseGasvtcoString(coordinates, parser);
        }
    }
}
