package com.tencent.vasdolly.common.apk;

import com.tencent.vasdolly.common.Pair;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ZipUtilsTest {
    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    // Compile on JDK 9+ and run on Java 8 to catch incompatible ByteBuffer calls.
    @Test
    public void findsEndOfCentralDirectoryWithComment() throws Exception {
        File file = folder.newFile();
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            zip.putNextEntry(new ZipEntry("classes.dex"));
            zip.closeEntry();
            zip.setComment("test");
        }

        try (RandomAccessFile zip = new RandomAccessFile(file, "r")) {
            Pair<ByteBuffer, Long> eocd = ZipUtils.findZipEndOfCentralDirectoryRecord(zip);
            assertNotNull(eocd);
            assertEquals(0x06054b50, eocd.getFirst().getInt(0));
            assertEquals(zip.length(), eocd.getSecond() + eocd.getFirst().remaining());
        }
    }
}
