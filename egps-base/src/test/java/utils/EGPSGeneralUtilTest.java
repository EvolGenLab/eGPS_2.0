package utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EGPSGeneralUtilTest {

    @TempDir
    Path directory;

    @Test
    void readsFileUrlWithEncodedSpace() throws Exception {
        Path file = directory.resolve("two words.txt");
        Files.writeString(file, "first\nsecond\n");
        assertEquals(List.of("first", "second"), EGPSGeneralUtil.readUrl(file.toUri().toString()));
    }

    @Test
    void malformedUriRetainsCheckedFailureAndCause() {
        MalformedURLException exception = assertThrows(MalformedURLException.class,
                () -> EGPSGeneralUtil.readUrl("http://[invalid"));
        assertInstanceOf(URISyntaxException.class, exception.getCause());
    }

    @Test
    void relativeUriRetainsCheckedFailure() {
        assertThrows(MalformedURLException.class, () -> EGPSGeneralUtil.readUrl("relative/path"));
    }
}
