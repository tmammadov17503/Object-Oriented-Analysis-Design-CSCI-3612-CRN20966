package Assignment_2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RingBufferTest {

    @Test
    void constructorInitializesCapacityAndSequence() {
        RingBuffer<Integer> buffer = new RingBuffer<>(3);

        assertEquals(3, buffer.getCapacity());
        assertEquals(0, buffer.getWriteSeq());
    }

    @Test
    void writeAdvancesSequenceAndRetainsLatestValuesAfterWrapAround() {
        RingBuffer<String> buffer = new RingBuffer<>(2);

        buffer.write("first");
        buffer.write("second");
        buffer.write("third");

        assertEquals(3, buffer.getWriteSeq());
        assertEquals("second", buffer.readAt(1));
        assertEquals("third", buffer.readAt(2));
    }

    @Test
    void negativeCapacityThrowsNegativeArraySizeException() {
        assertThrows(NegativeArraySizeException.class, () -> new RingBuffer<>(-1));
    }

    @Test
    void zeroCapacityThrowsArithmeticExceptionWhenWriting() {
        RingBuffer<Integer> buffer = new RingBuffer<>(0);

        assertThrows(ArithmeticException.class, () -> buffer.write(1));
    }
}
