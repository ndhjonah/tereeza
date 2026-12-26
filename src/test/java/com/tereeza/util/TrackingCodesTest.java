package com.tereeza.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TrackingCodesTest {

    private final TrackingCodes codes = new TrackingCodes(
            "test-pepper-test-pepper-test-pepper-1234".getBytes(StandardCharsets.UTF_8));

    @Test
    void sameSubmissionAlwaysGivesTheSameCode() {
        UUID id = UUID.randomUUID();
        assertThat(codes.generate(id, 0)).isEqualTo(codes.generate(id, 0));
    }

    @Test
    void anotherAttemptGivesADifferentCode() {
        UUID id = UUID.randomUUID();
        assertThat(codes.generate(id, 0)).isNotEqualTo(codes.generate(id, 1));
    }

    @Test
    void codesHaveTheRightLengthAndAlphabet() {
        String code = codes.generate(UUID.randomUUID(), 0);
        String alphabet = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";
        assertThat(code).hasSize(TrackingCodes.LENGTH);
        assertThat(code.chars().allMatch(c -> alphabet.indexOf(c) >= 0)).isTrue();
    }

    @Test
    void thousandsOfCodesDoNotCollide() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            seen.add(codes.generate(UUID.randomUUID(), 0));
        }
        assertThat(seen).hasSize(10_000);
    }

    @Test
    void differentSecretsGiveDifferentCodes() {
        TrackingCodes other = new TrackingCodes("another-pepper-another-pepper-12345".getBytes(StandardCharsets.UTF_8));
        UUID id = UUID.randomUUID();
        assertThat(other.generate(id, 0)).isNotEqualTo(codes.generate(id, 0));
    }

    @Test
    void typedCodesAreForgivingAboutCaseDashesAndLookAlikes() {
        assertThat(TrackingCodes.normalise("abcd-efgh-jkmn")).contains("ABCDEFGHJKMN");
        assertThat(TrackingCodes.normalise(" ABCD EFGH JKMN ")).contains("ABCDEFGHJKMN");
        assertThat(TrackingCodes.normalise("OILO-0110-0000")).contains("011001100000");
    }

    @Test
    void impossibleInputIsRejected() {
        assertThat(TrackingCodes.normalise(null)).isEmpty();
        assertThat(TrackingCodes.normalise("")).isEmpty();
        assertThat(TrackingCodes.normalise("ABCD-EFGH")).isEmpty();
        assertThat(TrackingCodes.normalise("ABCD-EFGH-JKMN-P")).isEmpty();
        assertThat(TrackingCodes.normalise("ABCD-EFGH-JKM!")).isEmpty();
        assertThat(TrackingCodes.normalise("ABCD-EFGH-JKMU")).isEmpty();
    }

    @Test
    void hashDiffersFromCodeAndIsStable() {
        String code = codes.generate(UUID.randomUUID(), 0);
        assertThat(codes.hash(code)).hasSize(64).isNotEqualTo(code).isEqualTo(codes.hash(code));
    }

    @Test
    void displayGroupsInFours() {
        assertThat(TrackingCodes.display("ABCDEFGHJKMN")).isEqualTo("ABCD-EFGH-JKMN");
    }
}