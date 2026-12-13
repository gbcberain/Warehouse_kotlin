package gbc.sa.warehouse.utils;

import org.junit.Test;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class PrintCopiesTest {
    @Test public void counterDefaultsToOneAndCannotLeaveLimits() {
        PrintCopies counter = new PrintCopies();
        assertEquals(1, counter.get());
        counter.decrease();
        assertEquals(1, counter.get());
        for (int i = 0; i < 10; i++) counter.increase();
        assertEquals(3, counter.get());
        for (int i = 0; i < 10; i++) counter.decrease();
        assertEquals(1, counter.get());
        assertEquals(1, new PrintCopies().get());
    }

    @Test public void sendsExactlySelectedCopiesInOrder() throws Exception {
        for (int count = 1; count <= 3; count++) {
            List<Integer> sent = new ArrayList<>();
            PrintCopies.send(count, number -> sent.add(number));
            assertEquals(Arrays.asList(1, 2, 3).subList(0, count), sent);
        }
    }

    @Test public void failureStopsFurtherCopiesWithoutRetry() throws Exception {
        List<Integer> attempted = new ArrayList<>();
        try {
            PrintCopies.send(3, number -> {
                attempted.add(number);
                if (number == 2) throw new IOException("Disconnected");
            });
            fail("Must propagate the transport error");
        } catch (IOException expected) {
            assertEquals(Arrays.asList(1, 2), attempted);
        }
    }

    @Test public void invalidCountsNeverSendAnything() throws Exception {
        for (int count : new int[]{-1, 0, 4, Integer.MAX_VALUE}) {
            try {
                PrintCopies.send(count, number -> fail("Invalid copy count must not print"));
                fail("Must reject invalid count");
            } catch (IllegalArgumentException expected) { }
        }
    }
}
