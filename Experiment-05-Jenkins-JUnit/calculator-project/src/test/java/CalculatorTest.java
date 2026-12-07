import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class CalculatorTest {

    @Test
    public void testAdd() {
        Calculator c = new Calculator();

        assertEquals(30, c.add(10, 20));
    }
}
