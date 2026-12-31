/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.test.core;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("PMD.SimplifiableTestAssertion") // The tests call equals() on purpose
public abstract class AbstractBeanTest<T> {
    protected abstract T buildPrimary();

    protected abstract T buildSecondary();

    @Test
    public void testIdentical() {
        T t = buildPrimary();
        assertEquals(t, t, "Identical");
    }

    @Test
    public void testNotEqualToNull() {
        assertNotEquals(buildPrimary(), null, "Not equal to null");
    }

    @Test
    public void testNotEqualToDifferentClass() {
        assertNotEquals(buildPrimary(), new Object(), "Not equal to different class");
    }

    @Test
    public void testEqual() {
        assertEquals(buildPrimary(), buildPrimary(), "Equal");
    }

    @Test
    public void testNotEqual() {
        assertNotEquals(buildPrimary(), buildSecondary(), "Not equal");
    }

    @Test
    public void testEqualHashCode() {
        assertEquals(buildPrimary().hashCode(), buildPrimary().hashCode(), "Equal hash code");
    }

    @Test
    public void testToString() {
        assertTrue(StringUtils.isNotBlank(buildPrimary().toString()), "To string");
    }
}
