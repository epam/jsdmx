package com.epam.jsdmx.json20.structure.writer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.epam.jsdmx.infomodel.sdmx30.AnnotationImpl;
import com.epam.jsdmx.infomodel.sdmx30.Artefacts;
import com.epam.jsdmx.infomodel.sdmx30.ArtefactsImpl;
import com.epam.jsdmx.infomodel.sdmx30.AttributeDescriptorImpl;
import com.epam.jsdmx.infomodel.sdmx30.CodelistImpl;
import com.epam.jsdmx.infomodel.sdmx30.DataAttributeImpl;
import com.epam.jsdmx.infomodel.sdmx30.DataStructureDefinitionImpl;
import com.epam.jsdmx.infomodel.sdmx30.IdentifiableArtefactReferenceImpl;
import com.epam.jsdmx.infomodel.sdmx30.InternationalString;
import com.epam.jsdmx.json20.structure.MaintainableArtifactsTestUtils;
import com.epam.jsdmx.serializer.common.StubDataStructureLocalRepresentationAdapter;
import com.epam.jsdmx.serializer.sdmx30.common.InMemoryDataLocation;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.javacrumbs.jsonunit.JsonAssert;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

/**
 * The expected files conform to the official SDMX-JSON 2.0.0 structure schema.
 */
class JsonWriterFactoryTest {

    private static final String CODELIST_JSON = "/serialization.expected/schema-compliant-codelist.json";
    private static final String DSD_JSON = "/serialization.expected/schema-compliant-data-structure-definition.json";
    private static final String DSD_WITHOUT_ATTRIBUTES_JSON = "/serialization.expected/schema-compliant-data-structure-definition-without-attributes.json";

    private final JsonWriterFactory jsonWriterFactory = new JsonWriterFactory(
        new ObjectMapper(),
        List.of(),
        new StubDataStructureLocalRepresentationAdapter()
    );

    @Test
    void writeCodelistWithoutExtensionsAndAnnotationText() throws IOException {
        assertWritten(CODELIST_JSON, artefactsOf(buildCodelist()));
    }

    @Test
    void writeDataStructureDefinitionWithDatasetLevelAttributes() throws IOException {
        assertWritten(DSD_JSON, artefactsOf(buildDataStructureDefinition(buildAttributeDescriptor())));
    }

    @Test
    void writeDataStructureDefinitionWithoutAttributes() throws IOException {
        assertWritten(DSD_WITHOUT_ATTRIBUTES_JSON, artefactsOf(buildDataStructureDefinition(buildEmptyAttributeDescriptor())));
    }

    @Test
    void readCodelistWithoutExtensionsAndAnnotationText() throws IOException {
        final var codelists = read(CODELIST_JSON).getCodelists();

        assertEquals(1, codelists.size());
        assertTrue(buildCodelist().deepEquals(codelists.iterator().next()));
    }

    @Test
    void readDataStructureDefinitionWithDatasetLevelAttributes() throws IOException {
        final var dataStructures = read(DSD_JSON).getDataStructures();

        assertEquals(1, dataStructures.size());
        assertTrue(buildDataStructureDefinition(buildAttributeDescriptor()).deepEquals(dataStructures.iterator().next()));
    }

    private void assertWritten(String expectedResource, Artefacts artefacts) throws IOException {
        final var outputStream = new ByteArrayOutputStream();

        jsonWriterFactory.newInstance(outputStream).write(artefacts);

        JsonAssert.assertJsonEquals(
            IOUtils.resourceToString(expectedResource, StandardCharsets.UTF_8),
            outputStream.toString(StandardCharsets.UTF_8),
            JsonAssert.whenIgnoringPaths("meta.id", "meta.prepared")
        );
    }

    private Artefacts read(String resource) throws IOException {
        return MaintainableArtifactsTestUtils.getStructureReader().read(new InMemoryDataLocation(IOUtils.resourceToByteArray(resource)));
    }

    private ArtefactsImpl artefactsOf(CodelistImpl codelist) {
        final var artefacts = new ArtefactsImpl();
        artefacts.setCodelists(new HashSet<>(Set.of(codelist)));
        return artefacts;
    }

    private ArtefactsImpl artefactsOf(DataStructureDefinitionImpl dataStructureDefinition) {
        final var artefacts = new ArtefactsImpl();
        artefacts.setDataStructures(new HashSet<>(Set.of(dataStructureDefinition)));
        return artefacts;
    }

    private CodelistImpl buildCodelist() {
        final var annotation = new AnnotationImpl();
        annotation.setId("WITHOUT_TEXT");
        annotation.setText(new InternationalString(Map.of()));

        final var codelist = MaintainableArtifactsTestUtils.buildCodeList();
        codelist.setExtensions(List.of());
        codelist.addAnnotation(annotation);
        return codelist;
    }

    private DataStructureDefinitionImpl buildDataStructureDefinition(AttributeDescriptorImpl attributeDescriptor) {
        final var dataStructureDefinition = MaintainableArtifactsTestUtils.buildDataStructureDefinition();
        dataStructureDefinition.setAttributeDescriptor(attributeDescriptor);
        dataStructureDefinition.setDimensionDescriptor(MaintainableArtifactsTestUtils.fillDimensionDescriptor());
        dataStructureDefinition.setMeasureDescriptor(MaintainableArtifactsTestUtils.fillMeasureDescriptor());
        return dataStructureDefinition;
    }

    private AttributeDescriptorImpl buildAttributeDescriptor() {
        final var attribute = new DataAttributeImpl();
        attribute.setId("DATASET_LEVEL");
        attribute.setMinOccurs(0);
        attribute.setMaxOccurs(1);
        attribute.setConceptIdentity(
            new IdentifiableArtefactReferenceImpl("urn:sdmx:org.sdmx.infomodel.conceptscheme.Concept=IMF:CONCEPTS(1.0.0).DATASET_LEVEL")
        );

        final var attributeDescriptor = MaintainableArtifactsTestUtils.fillAttributeDescriptor();
        attributeDescriptor.setComponents(List.of(attributeDescriptor.getComponents().get(0), attribute));
        return attributeDescriptor;
    }

    private AttributeDescriptorImpl buildEmptyAttributeDescriptor() {
        final var attributeDescriptor = new AttributeDescriptorImpl();
        attributeDescriptor.setId(StructureUtils.ATTRIBUTE_DESCRIPTOR_ID);
        return attributeDescriptor;
    }

}
