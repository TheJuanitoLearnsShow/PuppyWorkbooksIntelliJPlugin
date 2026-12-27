package rider.powerfx

import org.junit.Assert
import org.junit.Test
import rider.powerfx.PowerFxCatalog.all
import rider.powerfx.PowerFxCatalog.find

class PowerFxCatalogTest {
    @Test
    fun includesDocumentedFormulaNamesAndParameterLabels() {
        Assert.assertTrue(all().size >= 130)
        Assert.assertEquals("number", find("Abs")!!.parameters)
        Assert.assertEquals("table, condition, formula", find("LookUp")!!.parameters)
        Assert.assertEquals("jsonText, type", find("ParseJSON")!!.parameters)
        Assert.assertEquals("dataStructure, format", find("JSON")!!.parameters)
        Assert.assertEquals("tableOrRecord, oldColumnName, newColumnName, ...", find("RenameColumns")!!.parameters)
        Assert.assertEquals("message, traceSeverity, customRecord, traceOptions", find("Trace")!!.parameters)
        Assert.assertNotNull(find("With"))
    }
}
