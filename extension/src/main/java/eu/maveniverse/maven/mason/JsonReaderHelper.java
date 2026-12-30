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

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.maven.api.model.InputLocation;
import org.apache.maven.api.model.InputSource;
import org.apache.maven.api.xml.XmlNode;

/**
 * Helper methods for JSON/YAML parsing in Maven model readers.
 */
public class JsonReaderHelper {

    private JsonReaderHelper() {
        // prevent instantiation
    }

    /**
     * Converts a plural form to singular.
     */
    public static String toSingular(String plural) {
        if (plural.endsWith("ies")) {
            return plural.substring(0, plural.length() - 3) + "y";
        } else if (plural.endsWith("s")) {
            return plural.substring(0, plural.length() - 1);
        }
        return plural;
    }

    /**
     * Parses a GAV (GroupId:ArtifactId:Version) string.
     * With Maven 4's inference mechanism, all parts can be optional/empty
     * as they may be inferred from the parent or other sources.
     * @return String array containing [groupId, artifactId, version]
     */
    public static String[] parseGavString(String str, JsonParser parser) throws IOException {
        if (str == null) {
            throw new IOException("GAV string cannot be null at line "
                    + parser.currentLocation().getLineNr() + ", column "
                    + parser.currentLocation().getColumnNr());
        }

        String[] result = new String[3]; // [groupId, artifactId, version]

        // Handle empty string (all parts will be inferred)
        if (str.isEmpty()) {
            return result;
        }

        String[] parts = str.split(":", -1); // -1 to keep trailing empty strings
        if (parts.length > 3) {
            throw new IOException("GAV string must have at most 3 parts (groupId:artifactId[:version]), found "
                    + parts.length + " parts in '" + str + "' at line "
                    + parser.currentLocation().getLineNr()
                    + ", column " + parser.currentLocation().getColumnNr());
        }

        // All parts are optional with Maven 4 inference
        if (parts.length > 0) result[0] = parts[0].isEmpty() ? null : parts[0]; // groupId
        if (parts.length > 1) result[1] = parts[1].isEmpty() ? null : parts[1]; // artifactId
        if (parts.length > 2) result[2] = parts[2].isEmpty() ? null : parts[2]; // version

        return result;
    }

    /**
     * Parses a dependency coordinate string using Maven's standard format:
     * {@code groupId:artifactId[[:type[:classifier]]:version][@scope][?]}
     * <p>
     * With Maven 4's inference mechanism, groupId can be optional as it may be inferred
     * from dependency management or parent. ArtifactId is still required.
     * @return String array containing [groupId, artifactId, scope, version, type, classifier, optional]
     */
    public static String[] parseGasvtcoString(String str, JsonParser parser) throws IOException {
        if (str == null) {
            throw new IOException("Dependency coordinate string cannot be null at line "
                    + parser.currentLocation().getLineNr() + ", column "
                    + parser.currentLocation().getColumnNr());
        }

        // Handle optional marker
        boolean optional = str.endsWith("?");
        if (optional) {
            str = str.substring(0, str.length() - 1);
        }

        // Split scope from main coordinates
        String[] scopeSplit = str.split("@", 2);
        String coords = scopeSplit[0];
        String scope = scopeSplit.length > 1 ? scopeSplit[1] : null;

        String[] result = new String[7]; // [groupId, artifactId, scope, version, type, classifier, optional]

        // Handle empty coordinates (only scope and/or optional specified)
        if (coords.isEmpty()) {
            result[2] = scope;
            result[6] = optional ? "true" : null;
            return result;
        }

        // Maven standard coordinate format: groupId:artifactId[[:type[:classifier]]:version]
        //   2 parts: g:a
        //   3 parts: g:a:v
        //   4 parts: g:a:type:v
        //   5 parts: g:a:type:classifier:v
        String[] parts = coords.split(":", -1); // -1 to keep trailing empty strings
        if (parts.length > 5) {
            throw new IOException("Dependency coordinate string must have at most 5 parts"
                    + " (groupId:artifactId[[:type[:classifier]]:version]), found "
                    + parts.length + " parts in '" + str + "' at line "
                    + parser.currentLocation().getLineNr()
                    + ", column " + parser.currentLocation().getColumnNr());
        }

        // Before 0.4.0 the version came third, where the type is now
        if (parts.length > 3 && parts[2].matches("(\\d|\\$\\{).*")) {
            throw new IOException("Dependency coordinate string '" + str + "' has '" + parts[2]
                    + "' as type, but it looks like a version; since Mason 0.4.0 the version comes last"
                    + " (groupId:artifactId[[:type[:classifier]]:version]), at line "
                    + parser.currentLocation().getLineNr()
                    + ", column " + parser.currentLocation().getColumnNr());
        }

        if (parts.length > 0) result[0] = parts[0].isEmpty() ? null : parts[0]; // groupId
        if (parts.length > 1) result[1] = parts[1].isEmpty() ? null : parts[1]; // artifactId
        if (parts.length == 3) {
            result[3] = parts[2].isEmpty() ? null : parts[2]; // version
        } else if (parts.length == 4) {
            result[4] = parts[2].isEmpty() ? null : parts[2]; // type
            result[3] = parts[3].isEmpty() ? null : parts[3]; // version
        } else if (parts.length == 5) {
            result[4] = parts[2].isEmpty() ? null : parts[2]; // type
            result[5] = parts[3].isEmpty() ? null : parts[3]; // classifier
            result[3] = parts[4].isEmpty() ? null : parts[4]; // version
        }

        // Set scope and optional flag
        result[2] = scope; // scope
        result[6] = optional ? "true" : null;

        return result;
    }

    /**
     * Creates an InputLocation if location tracking is enabled.
     */
    public static InputLocation createLocation(
            JsonParser parser, InputSource inputSrc, boolean addLocationInformation) {
        return addLocationInformation
                ? new InputLocation(
                        parser.currentLocation().getLineNr(),
                        parser.currentLocation().getColumnNr(),
                        inputSrc)
                : null;
    }

    /**
     * Gets a boolean value from a string with a default value.
     */
    public static boolean getBooleanValue(String s, String attribute, JsonParser parser, boolean defaultValue)
            throws IOException {
        if (s != null && !s.isEmpty()) {
            return Boolean.parseBoolean(s);
        }
        return defaultValue;
    }

    /**
     * Gets an integer value from a string with a default value.
     */
    public static int getIntegerValue(String s, String attribute, JsonParser parser, boolean strict, int defaultValue)
            throws IOException {
        if (s != null) {
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException nfe) {
                if (strict) {
                    throw new IOException("Unable to parse element '" + attribute + "', must be an integer");
                }
            }
        }
        return defaultValue;
    }

    /**
     * Builds an XmlNode from a JSON parser stream.
     */
    public static XmlNode buildXmlNode(JsonParser parser) throws IOException {
        return buildXmlNode(parser, null, false);
    }

    /**
     * Builds an XmlNode from a JSON parser stream.
     */
    public static XmlNode buildXmlNode(JsonParser parser, InputSource inputSrc, boolean addLocationInformation)
            throws IOException {
        String name = parser.currentName();
        if (name == null) {
            throw new IOException("Node name cannot be null at line "
                    + parser.currentLocation().getLineNr() + ", column "
                    + parser.currentLocation().getColumnNr());
        }

        String value = null;
        Map<String, String> attributes = new LinkedHashMap<>();
        List<XmlNode> children = new ArrayList<>();
        InputLocation location = addLocationInformation
                ? new InputLocation(
                        parser.currentLocation().getLineNr(),
                        parser.currentLocation().getColumnNr(),
                        inputSrc)
                : null;

        JsonToken token = parser.nextToken();
        if (token == JsonToken.VALUE_NULL) {
            return XmlNode.newInstance(name, null, attributes, children, location);
        }

        while (token != JsonToken.END_OBJECT && token != null) {
            if (token == JsonToken.FIELD_NAME) {
                String fieldName = parser.currentName();
                token = parser.nextToken();

                if (token == JsonToken.START_OBJECT) {
                    children.add(buildXmlNode(parser, inputSrc, addLocationInformation));
                } else if (token == JsonToken.START_ARRAY) {
                    List<XmlNode> arrayChildren = new ArrayList<>();
                    String singularName = toSingular(fieldName);

                    while ((token = parser.nextToken()) != JsonToken.END_ARRAY) {
                        if (token == JsonToken.START_OBJECT) {
                            // Look ahead to see if this is a wrapper object
                            token = parser.nextToken();
                            if (token == JsonToken.FIELD_NAME) {
                                String firstField = parser.currentName();
                                if (firstField.equals(singularName)) {
                                    // Skip the wrapper field, use its contents directly
                                    token = parser.nextToken(); // Move to the start of inner object
                                    if (token == JsonToken.START_OBJECT) {
                                        Map<String, String> objAttributes = new LinkedHashMap<>();
                                        List<XmlNode> objectChildren = new ArrayList<>();
                                        while ((token = parser.nextToken()) != JsonToken.END_OBJECT) {
                                            if (token == JsonToken.FIELD_NAME) {
                                                String objFieldName = parser.currentName();
                                                token = parser.nextToken();
                                                if (objFieldName.startsWith("@")) {
                                                    objAttributes.put(objFieldName.substring(1), parser.getText());
                                                } else {
                                                    objectChildren.add(XmlNode.newInstance(
                                                            objFieldName,
                                                            parser.getText(),
                                                            new LinkedHashMap<>(),
                                                            new ArrayList<>(),
                                                            createLocation(parser, inputSrc, addLocationInformation)));
                                                }
                                            }
                                        }
                                        parser.nextToken(); // Skip the outer object's END_OBJECT
                                        arrayChildren.add(XmlNode.newInstance(
                                                singularName,
                                                null,
                                                objAttributes,
                                                objectChildren,
                                                createLocation(parser, inputSrc, addLocationInformation)));
                                    }
                                } else {
                                    // Regular object, process its fields
                                    Map<String, String> objAttributes = new LinkedHashMap<>();
                                    List<XmlNode> objectChildren = new ArrayList<>();
                                    parser.currentName(); // Reset to first field
                                    while (token == JsonToken.FIELD_NAME) {
                                        String objFieldName = parser.currentName();
                                        token = parser.nextToken();
                                        if (objFieldName.startsWith("@")) {
                                            objAttributes.put(objFieldName.substring(1), parser.getText());
                                        } else {
                                            objectChildren.add(XmlNode.newInstance(
                                                    objFieldName,
                                                    parser.getText(),
                                                    new LinkedHashMap<>(),
                                                    new ArrayList<>(),
                                                    createLocation(parser, inputSrc, addLocationInformation)));
                                        }
                                        token = parser.nextToken();
                                    }
                                    arrayChildren.add(XmlNode.newInstance(
                                            singularName,
                                            null,
                                            objAttributes,
                                            objectChildren,
                                            createLocation(parser, inputSrc, addLocationInformation)));
                                }
                            }
                        } else if (token.isScalarValue()) {
                            arrayChildren.add(XmlNode.newInstance(
                                    singularName,
                                    parser.getText(),
                                    new LinkedHashMap<>(),
                                    new ArrayList<>(),
                                    createLocation(parser, inputSrc, addLocationInformation)));
                        }
                    }
                    children.add(XmlNode.newInstance(
                            fieldName,
                            null,
                            new LinkedHashMap<>(),
                            arrayChildren,
                            createLocation(parser, inputSrc, addLocationInformation)));
                } else if (token.isScalarValue()) {
                    if (fieldName.startsWith("@")) {
                        attributes.put(fieldName.substring(1), parser.getText());
                    } else {
                        children.add(XmlNode.newInstance(
                                fieldName,
                                parser.getText(),
                                new LinkedHashMap<>(),
                                new ArrayList<>(),
                                createLocation(parser, inputSrc, addLocationInformation)));
                    }
                }
            } else if (token.isScalarValue()) {
                value = parser.getText();
            }
            token = parser.nextToken();
        }

        return XmlNode.newInstance(name, value, attributes, children, location);
    }
}
