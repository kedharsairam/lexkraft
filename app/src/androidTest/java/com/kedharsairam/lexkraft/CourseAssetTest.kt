package com.kedharsairam.lexkraft

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kedharsairam.lexkraft.core.content.CourseRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * On-device proof that the shipped German asset loads through the real
 * repository path (AssetManager -> decode) and keeps its authored shape.
 * The JVM suite pins the file on disk; this pins the APK.
 */
@RunWith(AndroidJUnit4::class)
class CourseAssetTest {

    @Test
    fun bundledGermanCourseLoadsOnDevice() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val course = CourseRepository.load(context.applicationContext.assets, "german.json")
        assertEquals("German", course.language)
        assertEquals(55, course.units.size)
        assertEquals((1..55).toList(), course.units.map { it.number })
        for (unit in course.units) {
            assertEquals(8, unit.leaves.size)
            assertTrue(unit.leaves.all { it.blocks.isNotEmpty() || it.label.isNotBlank() })
        }
    }
}
