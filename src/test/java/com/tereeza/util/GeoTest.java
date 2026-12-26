package com.tereeza.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class GeoTest {

    @Test
    void samePointIsZeroMetresApart() {
        assertThat(Geo.distanceMetres(0.35, 32.58, 0.35, 32.58)).isZero();
    }

    @Test
    void oneDegreeOfLongitudeAtTheEquatorIsAbout111Kilometres() {
        assertThat(Geo.distanceMetres(0, 0, 0, 1)).isCloseTo(111_195, within(100.0));
    }

    @Test
    void tinyOffsetsAreMeasuredInMetres() {
        assertThat(Geo.distanceMetres(0.3500, 32.5800, 0.3501, 32.5800)).isCloseTo(11.1, within(0.3));
    }

    @Test
    void distanceIsTheSameInBothDirections() {
        double ab = Geo.distanceMetres(0.35, 32.58, 2.77, 32.29);
        double ba = Geo.distanceMetres(2.77, 32.29, 0.35, 32.58);
        assertThat(ab).isCloseTo(ba, within(1e-6));
    }
}