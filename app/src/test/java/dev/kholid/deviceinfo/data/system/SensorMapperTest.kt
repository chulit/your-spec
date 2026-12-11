package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.SensorCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class SensorMapperTest {
    @Test
    fun categorizesMotionPositionEnvironmentAndOtherSensors() {
        val accel = mapRawSensor(RawSensor("BMI160", "Bosch", 1, "android.sensor.accelerometer", 78f, 0.01f, 0.2f))
        val mag = mapRawSensor(RawSensor("AK09918", "AKM", 2, "android.sensor.magnetic_field", 4912f, 0.15f, 1.1f))
        val light = mapRawSensor(RawSensor("TMD3702", "AMS", 5, "android.sensor.light", 40000f, 1f, 0.1f))
        val custom = mapRawSensor(RawSensor("Custom", "Vendor", 65536, null, 1f, 1f, 0f))

        assertEquals(SensorCategory.MOTION, accel.category)
        assertEquals(SensorCategory.POSITION, mag.category)
        assertEquals(SensorCategory.ENVIRONMENT, light.category)
        assertEquals(SensorCategory.OTHER, custom.category)
        assertEquals("Sensor #65536", custom.typeName)
    }
}
