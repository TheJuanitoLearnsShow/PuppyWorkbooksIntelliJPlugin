package com.puppyworkbooks.rider.powerfx;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PowerFxCatalogTest {
    @Test
    public void includesDocumentedFormulaNamesAndParameterLabels() {
        assertTrue(PowerFxCatalog.all().size() >= 130);
        assertEquals("number", PowerFxCatalog.find("Abs").parameters());
        assertEquals("table, condition, formula", PowerFxCatalog.find("LookUp").parameters());
        assertEquals("jsonText, type", PowerFxCatalog.find("ParseJSON").parameters());
        assertEquals("dataStructure, format", PowerFxCatalog.find("JSON").parameters());
        assertEquals("tableOrRecord, oldColumnName, newColumnName, ...", PowerFxCatalog.find("RenameColumns").parameters());
        assertEquals("message, traceSeverity, customRecord, traceOptions", PowerFxCatalog.find("Trace").parameters());
        assertNotNull(PowerFxCatalog.find("With"));
    }
}
