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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.stream.XMLStreamException;
import org.apache.maven.api.model.Build;
import org.apache.maven.api.model.Dependency;
import org.apache.maven.api.model.Extension;
import org.apache.maven.api.model.Model;
import org.apache.maven.api.model.Parent;
import org.apache.maven.api.model.Plugin;
import org.apache.maven.api.model.PluginManagement;
import org.apache.maven.api.model.Prerequisites;
import org.apache.maven.api.model.ReportPlugin;
import org.apache.maven.api.model.Reporting;
import org.apache.maven.api.services.Sources;
import org.apache.maven.api.xml.XmlNode;
import org.apache.maven.model.v4.MavenStaxWriter;
import org.junit.jupiter.api.Test;

class YamlParserTest {

    @Test
    void testParse() throws Exception {
        Model actual = loadAndParse("pom.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .parent(Parent.newBuilder()
                        .groupId("org.apache.maven.extensions")
                        .artifactId("maven-extensions")
                        .version("40")
                        .build())
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .properties(mapOf(
                        "my.property", "foo",
                        "pluginVersion", "3.9"))
                .dependencies(List.of(Dependency.newBuilder()
                        .groupId("org.apache.maven")
                        .artifactId("maven-api-core")
                        .version("4.0.0-alpha-8-SNAPSHOT")
                        .build()))
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testBuildPluginManagement() throws Exception {
        Model actual = loadAndParse("build-plugin-management.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .build(Build.newBuilder()
                        .pluginManagement(PluginManagement.newBuilder()
                                .plugins(List.of(
                                        Plugin.newBuilder()
                                                .groupId("org.apache.maven.plugins")
                                                .artifactId("maven-compiler-plugin")
                                                .version("3.11.0")
                                                .build(),
                                        Plugin.newBuilder()
                                                .groupId("org.apache.maven.plugins")
                                                .artifactId("maven-checkstyle-plugin")
                                                .version("3.3.0")
                                                .configuration(XmlNode.newInstance(
                                                        "configuration",
                                                        null,
                                                        null,
                                                        List.of(
                                                                XmlNode.newInstance("source", "17", null, null, null),
                                                                XmlNode.newInstance("target", "17", null, null, null)),
                                                        null))
                                                .build(),
                                        Plugin.newBuilder()
                                                .groupId("org.apache.maven.plugins")
                                                .artifactId("maven-site-plugin")
                                                .version("3.12.1")
                                                .configuration(XmlNode.newInstance(
                                                        "configuration",
                                                        null,
                                                        null,
                                                        List.of(XmlNode.newInstance("locales", "en", null, null, null)),
                                                        null))
                                                .build(),
                                        Plugin.newBuilder()
                                                .groupId("org.apache.maven.plugins")
                                                .artifactId("maven-deploy-plugin")
                                                .version("3.1.1")
                                                .configuration(XmlNode.newInstance(
                                                        "configuration",
                                                        null,
                                                        null,
                                                        List.of(XmlNode.newInstance("skip", "false", null, null, null)),
                                                        null))
                                                .build(),
                                        Plugin.newBuilder()
                                                .groupId("org.apache.maven.plugins")
                                                .artifactId("maven-javadoc-plugin")
                                                .version("3.5.0")
                                                .build()))
                                .build())
                        .build())
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testBuildPlugins() throws Exception {
        Model actual = loadAndParse("build-plugins.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .build(Build.newBuilder()
                        .plugins(List.of(
                                Plugin.newBuilder()
                                        .groupId("org.apache.maven.plugins")
                                        .artifactId("maven-compiler-plugin")
                                        .version("3.11.0")
                                        .build(),
                                Plugin.newBuilder()
                                        .groupId("org.apache.maven.plugins")
                                        .artifactId("maven-checkstyle-plugin")
                                        .version("3.3.0")
                                        .configuration(XmlNode.newInstance(
                                                "configuration",
                                                null,
                                                null,
                                                List.of(
                                                        XmlNode.newInstance("source", "17", null, null, null),
                                                        XmlNode.newInstance("target", "17", null, null, null)),
                                                null))
                                        .build(),
                                Plugin.newBuilder()
                                        .groupId("org.apache.maven.plugins")
                                        .artifactId("maven-site-plugin")
                                        .version("3.12.1")
                                        .configuration(XmlNode.newInstance(
                                                "configuration",
                                                null,
                                                null,
                                                List.of(XmlNode.newInstance("locales", "en", null, null, null)),
                                                null))
                                        .build(),
                                Plugin.newBuilder()
                                        .groupId("org.apache.maven.plugins")
                                        .artifactId("maven-deploy-plugin")
                                        .configuration(XmlNode.newInstance(
                                                "configuration",
                                                null,
                                                null,
                                                List.of(XmlNode.newInstance("skip", "false", null, null, null)),
                                                null))
                                        .build(),
                                Plugin.newBuilder()
                                        .groupId("org.apache.maven.plugins")
                                        .artifactId("maven-javadoc-plugin")
                                        .build()))
                        .build())
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testBuildPluginConfigAttributes() throws Exception {
        Model actual = loadAndParse("build-plugin-config-attributes.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .build(Build.newBuilder()
                        .plugins(List.of(Plugin.newBuilder()
                                .groupId("org.apache.maven.plugins")
                                .artifactId("maven-shade-plugin")
                                .version("3.5.0")
                                .configuration(XmlNode.newInstance(
                                        "configuration",
                                        null,
                                        null,
                                        List.of(XmlNode.newInstance(
                                                "transformers",
                                                null,
                                                null,
                                                List.of(
                                                        XmlNode.newInstance(
                                                                "transformer",
                                                                null,
                                                                Map.of(
                                                                        "implementation",
                                                                        "org.apache.maven.plugins.shade.resource.ManifestResourceTransformer"),
                                                                List.of(XmlNode.newInstance(
                                                                        "mainClass",
                                                                        "com.example.Main",
                                                                        null,
                                                                        null,
                                                                        null)),
                                                                null),
                                                        XmlNode.newInstance(
                                                                "transformer",
                                                                null,
                                                                Map.of(
                                                                        "implementation",
                                                                        "org.apache.maven.plugins.shade.resource.ServicesResourceTransformer"),
                                                                null,
                                                                null)),
                                                null)),
                                        null))
                                .build()))
                        .build())
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testBuildPluginConfigAttributesWrapper() throws Exception {
        Model actual = loadAndParse("build-plugin-config-attributes-wrapper.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .build(Build.newBuilder()
                        .plugins(List.of(Plugin.newBuilder()
                                .groupId("org.apache.maven.plugins")
                                .artifactId("maven-shade-plugin")
                                .version("3.5.0")
                                .configuration(XmlNode.newInstance(
                                        "configuration",
                                        null,
                                        null,
                                        List.of(XmlNode.newInstance(
                                                "transformers",
                                                null,
                                                null,
                                                List.of(XmlNode.newInstance(
                                                        "transformer",
                                                        null,
                                                        Map.of(
                                                                "implementation",
                                                                "org.apache.maven.plugins.shade.resource.ManifestResourceTransformer"),
                                                        List.of(XmlNode.newInstance(
                                                                "mainClass", "com.example.Main", null, null, null)),
                                                        null)),
                                                null)),
                                        null))
                                .build()))
                        .build())
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testBuildPluginConfigNestedInArrayElements() throws Exception {
        Model actual = loadAndParse("build-plugin-config-nested.yaml");
        XmlNode expected = node(
                "configuration",
                node(
                        "relocations",
                        node(
                                "relocation",
                                leaf("pattern", "a"),
                                node("excludes", leaf("exclude", "a.One"), leaf("exclude", "a.Two")),
                                node("extra", leaf("key", "value")),
                                leaf("shadedPattern", "shaded.a")),
                        node("relocation"),
                        node("relocation", leaf("pattern", "b"), node("excludes", leaf("exclude", "b.One"))),
                        node("relocation", leaf("pattern", "c"))),
                node("includes", leaf("include", "x"), leaf("include", "y")),
                node("rows", node("row", leaf("row", "a")), node("row", leaf("row", "b"), leaf("row", "c"))),
                leaf("after", "still-here"));

        assertEquals(
                expected.toString(),
                actual.getBuild().getPlugins().get(0).getConfiguration().toString());
    }

    private static XmlNode node(String name, XmlNode... children) {
        return XmlNode.newInstance(name, null, null, List.of(children), null);
    }

    private static XmlNode leaf(String name, String value) {
        return XmlNode.newInstance(name, value, null, null, null);
    }

    @Test
    void testBuildExtensions() throws Exception {
        Model actual = loadAndParse("build-extensions.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .build(Build.newBuilder()
                        .extensions(List.of(Extension.newBuilder()
                                .groupId("org.apache.maven.extensions")
                                .artifactId("maven-build-cache-extension")
                                .version("1.0.0")
                                .build()))
                        .build())
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testPrerequisites() throws Exception {
        Model actual = loadAndParse("prerequisites.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .prerequisites(Prerequisites.newBuilder().maven("3.3.1").build())
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testParent() throws Exception {
        Model actual = loadAndParse("parent.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .parent(Parent.newBuilder()
                        .groupId("org.apache")
                        .artifactId("apache")
                        .version("28")
                        .build())
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testProperties() throws Exception {
        Model actual = loadAndParse("properties.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .properties(mapOf(
                        "project.build.sourceEncoding", "UTF-8",
                        "maven.compiler.release", "17"))
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testPomId() throws Exception {
        Model actual = loadAndParse("pom-id.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testReportPlugins() throws Exception {
        Model actual = loadAndParse("report-plugins.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .name("Maven YAML Extension")
                .reporting(Reporting.newBuilder()
                        .plugins(List.of(ReportPlugin.newBuilder()
                                .groupId("org.apache.maven.plugins")
                                .artifactId("maven-surefire-report-plugin")
                                .version("3.1.2")
                                .configuration(XmlNode.newInstance(
                                        "configuration",
                                        null,
                                        null,
                                        List.of(XmlNode.newInstance("showSuccess", "true", null, null, null)),
                                        null))
                                .build()))
                        .build())
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testDependencyId() throws Exception {
        Model actual = loadAndParse("dependency-id.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .dependencies(List.of(
                        Dependency.newBuilder()
                                .groupId("org.apache.maven")
                                .artifactId("maven-core")
                                .version("3.9.0")
                                .build(),
                        Dependency.newBuilder()
                                .groupId("org.junit.jupiter")
                                .artifactId("junit-jupiter-api")
                                .version("5.9.3")
                                .scope("test")
                                .build()))
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testParentId() throws Exception {
        Model actual = loadAndParse("parent-id.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .groupId("org.apache.maven.extensions")
                .artifactId("maven-yaml-extension")
                .version("1.0.0-SNAPSHOT")
                .parent(Parent.newBuilder()
                        .groupId("org.apache")
                        .artifactId("apache")
                        .version("28")
                        .build())
                .build();

        assertModelEquals(expected, actual);
    }

    @Test
    void testDependencyGavParsing() throws Exception {
        Model actual = loadAndParse("dependency-gav.yaml");
        Model expected = Model.newBuilder()
                .modelVersion("4.0.0")
                .dependencies(List.of(
                        // Simple g:a:v
                        Dependency.newBuilder()
                                .groupId("org.apache.maven")
                                .artifactId("maven-core")
                                .version("3.9.0")
                                .build(),
                        // g:a:scope:v
                        Dependency.newBuilder()
                                .groupId("org.junit.jupiter")
                                .artifactId("junit-jupiter")
                                .scope("test")
                                .version("5.9.3")
                                .build(),
                        // g:a:type:v
                        Dependency.newBuilder()
                                .groupId("org.apache.maven")
                                .artifactId("maven-model")
                                .version("3.9.0")
                                .type("jar")
                                .build(),
                        // g:a:type:v@scope
                        Dependency.newBuilder()
                                .groupId("org.apache.maven")
                                .artifactId("maven-core")
                                .scope("provided")
                                .version("3.9.0")
                                .type("jar")
                                .build(),
                        // g:a:type:classifier:v@scope
                        Dependency.newBuilder()
                                .groupId("org.apache.maven")
                                .artifactId("maven-core")
                                .scope("test")
                                .version("3.9.0")
                                .type("test-jar")
                                .classifier("tests")
                                .build()))
                .build();

        assertModelEquals(expected, actual);
    }

    private Model loadAndParse(String filename) throws Exception {
        Path file = Path.of("src/test/resources/yaml/", filename);

        return new MasonParser().parse(Sources.fromPath(file), Map.of());
    }

    private <K, V> Map<K, V> mapOf(K k1, V v1, K k2, V v2) {
        LinkedHashMap<K, V> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        return Collections.unmodifiableMap(map);
    }

    private void assertModelEquals(Model expected, Model actual) {
        try {
            StringWriter s1 = new StringWriter(1024);
            new MavenStaxWriter().write(s1, expected);
            StringWriter s2 = new StringWriter(1024);
            new MavenStaxWriter().write(s2, actual);
            String str1 = s1.toString().replaceAll("<!--.*?-->", "");
            String str2 = s2.toString().replaceAll("<!--.*?-->", "");
            assertEquals(str1, str2);
        } catch (IOException | XMLStreamException e) {
            throw new RuntimeException(e);
        }
    }
}
