package com.datepe.photoanalyzer.data.repository

import android.media.ExifInterface
import org.junit.Assert.assertEquals
import org.junit.Test

class ImageProcessorTest {

    @Test
    fun `verify exif orientation constants`() {
        assertEquals(ExifInterface.ORIENTATION_ROTATE_90, 6)
        assertEquals(ExifInterface.ORIENTATION_NORMAL, 1)
        assertEquals(ExifInterface.ORIENTATION_ROTATE_180, 3)
        assertEquals(ExifInterface.ORIENTATION_ROTATE_270, 8)
    }
}
