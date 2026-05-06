package Assignment_2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ReaderTest {

    @Test
    void readReturnsNullWhenNoDataHasBeenWritten() {
        RingBuffer<Integer> buffer = new RingBuffer<>(3);
        Reader<Integer> reader = new Reader<>(buffer);

        assertNull(reader.read());
    }

    @Test
    void readerConsumesValuesInWriteOrderUntilCaughtUp() {
        RingBuffer<Integer> buffer = new RingBuffer<>(4);
        Reader<Integer> reader = new Reader<>(buffer);

        buffer.write(10);
        buffer.write(20);
        buffer.write(30);

        assertEquals(Integer.valueOf(10), reader.read());
        assertEquals(Integer.valueOf(20), reader.read());
        assertEquals(Integer.valueOf(30), reader.read());
        assertNull(reader.read());
    }

    @Test
    void readersAdvanceIndependently() {
        RingBuffer<Integer> buffer = new RingBuffer<>(4);
        Reader<Integer> firstReader = new Reader<>(buffer);
        Reader<Integer> secondReader = new Reader<>(buffer);

        buffer.write(1);
        buffer.write(2);
        buffer.write(3);

        assertEquals(Integer.valueOf(1), firstReader.read());
        assertEquals(Integer.valueOf(2), firstReader.read());
        assertEquals(Integer.valueOf(1), secondReader.read());

        buffer.write(4);

        assertEquals(Integer.valueOf(3), firstReader.read());
        assertEquals(Integer.valueOf(4), firstReader.read());
        assertNull(firstReader.read());

        assertEquals(Integer.valueOf(2), secondReader.read());
        assertEquals(Integer.valueOf(3), secondReader.read());
        assertEquals(Integer.valueOf(4), secondReader.read());
        assertNull(secondReader.read());
    }

    @Test
    void readerAtCapacityBoundaryCanStillReadAllValues() {
        RingBuffer<Integer> buffer = new RingBuffer<>(3);
        Reader<Integer> reader = new Reader<>(buffer);

        buffer.write(1);
        buffer.write(2);
        buffer.write(3);

        assertEquals(Integer.valueOf(1), reader.read());
        assertEquals(Integer.valueOf(2), reader.read());
        assertEquals(Integer.valueOf(3), reader.read());
        assertNull(reader.read());
    }

    @Test
    void slowReaderSkipsOverwrittenValuesAndStartsFromOldestAvailableEntry() {
        RingBuffer<Integer> buffer = new RingBuffer<>(3);
        Reader<Integer> reader = new Reader<>(buffer);

        buffer.write(1);
        buffer.write(2);
        buffer.write(3);
        buffer.write(4);
        buffer.write(5);

        assertEquals(Integer.valueOf(3), reader.read());
        assertEquals(Integer.valueOf(4), reader.read());
        assertEquals(Integer.valueOf(5), reader.read());
        assertNull(reader.read());
    }

    @Test
    void readerCreatedAfterWritesStartsFromCurrentWriteSequence() {
        RingBuffer<Integer> buffer = new RingBuffer<>(4);

        buffer.write(1);
        buffer.write(2);

        Reader<Integer> lateReader = new Reader<>(buffer);

        assertNull(lateReader.read());

        buffer.write(3);

        assertEquals(Integer.valueOf(3), lateReader.read());
        assertNull(lateReader.read());
    }

    @Test
    void readerCanAdvancePastStoredNullValues() {
        RingBuffer<String> buffer = new RingBuffer<>(3);
        Reader<String> reader = new Reader<>(buffer);

        buffer.write(null);
        buffer.write("after-null");

        assertNull(reader.read());
        assertEquals("after-null", reader.read());
        assertNull(reader.read());
    }
}
