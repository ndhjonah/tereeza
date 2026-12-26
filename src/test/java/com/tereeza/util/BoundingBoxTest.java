package com.tereeza.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class BoundingBoxTest {

    @Test
    void fiftyMetresIsAboutFourHundredthsOfAThousandthOfADegreeOfLatitude() {
        BoundingBox box = BoundingBox.around(0.35, 32.58, 50);
        assertThat(box.maxLat() - 0.35).isCloseTo(0.00045, within(0.00001));
        assertThat(0.35 - box.minLat()).isCloseTo(0.00045, within(0.00001));
    }

    @Test
    void boxIsCentredOnThePoint() {
        BoundingBox box = BoundingBox.around(2.77, 32.29, 50);
        assertThat((box.minLat() + box.maxLat()) / 2).isCloseTo(2.77, within(1e-9));
        assertThat((box.minLng() + box.maxLng()) / 2).isCloseTo(32.29, within(1e-9));
    }
}