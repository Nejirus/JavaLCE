package dev.legacyconsole.client.input;

import static org.junit.Assert.*;

import org.junit.Test;

public class InputMathTest {
  @Test
  public void forwardTravelIgnoresSmallSidewaysDeflections() {
    for (float side : new float[] {-.3f, -.2f, 0, .2f, .3f}) {
      assertArrayEquals(new float[] {0, 1}, InputMath.lceMovementStick(side, -1), 0);
    }
  }

  @Test
  public void legacyDeadZoneMatchesTheFirstSignedIntegerStep() {
    float boundary = 10000f / 32767f;
    float firstStep = 10001f / 32767f;
    assertEquals(0, InputMath.lceMovementAxis(boundary), 0);
    assertEquals(0, InputMath.lceMovementAxis(-boundary), 0);
    assertEquals(1f / 22767f, InputMath.lceMovementAxis(firstStep), 0);
    assertEquals(-1f / 22767f, InputMath.lceMovementAxis(-firstStep), 0);
  }

  @Test
  public void boatThrustDoesNotChangeWhenTheSidewaysAxisChanges() {
    assertEquals(
        InputMath.lceMovementStick(.1f, -.5f)[1],
        InputMath.lceMovementStick(.8f, -.5f)[1],
        0);
    assertArrayEquals(new float[] {0, -1}, InputMath.lceMovementStick(0, 1), 0);
    assertArrayEquals(new float[] {1, 0}, InputMath.lceMovementStick(1, 0), 0);
    assertArrayEquals(new float[] {-1, 0}, InputMath.lceMovementStick(-1, 0), 0);
  }

  @Test
  public void widerStickAnglesFallBelowNativeSprintThresholdAndKeepSidewaysInput() {
    float[] at30 = InputMath.lceMovementStick(.5f, -(float) Math.cos(Math.toRadians(30)));
    float[] at32 = InputMath.lceMovementStick(
        (float) Math.sin(Math.toRadians(32)), -(float) Math.cos(Math.toRadians(32)));
    assertTrue(at30[1] >= .8f);
    assertTrue(at32[1] < .8f);
    assertTrue(at32[0] > 0);
  }

  @Test
  public void driftingStickIsNeutral() {
    assertArrayEquals(new float[] {0, 0}, InputMath.radial(.08f, -.07f, .18f), 0);
  }

  @Test
  public void diagonalInputIsNormalizedAndFullTravelRemainsAvailable() {
    float[] diagonal = InputMath.radial(1, 1, .18f);
    assertEquals(1, Math.sqrt(diagonal[0] * diagonal[0] + diagonal[1] * diagonal[1]), .0001);
    assertArrayEquals(new float[] {-1, 0}, InputMath.radial(-1, 0, .18f), .0001f);
  }

  @Test
  public void responseIsContinuousAtDeadzone() {
    assertArrayEquals(new float[] {.5f, 0}, InputMath.radial(.6f, 0, .2f), .0001f);
  }

  @org.junit.Test
  public void sdlAxesUseUpPositiveWithoutFlippingHorizontalMovement() {
    org.junit.Assert.assertArrayEquals(new float[] {0, 1}, InputMath.sdlStick(0, -1, .18f), .0001f);
    org.junit.Assert.assertArrayEquals(new float[] {0, -1}, InputMath.sdlStick(0, 1, .18f), .0001f);
    org.junit.Assert.assertArrayEquals(new float[] {1, 0}, InputMath.sdlStick(1, 0, .18f), .0001f);
    org.junit.Assert.assertArrayEquals(
        new float[] {-1, 0}, InputMath.sdlStick(-1, 0, .18f), .0001f);
  }
}
