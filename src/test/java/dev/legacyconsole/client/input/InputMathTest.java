package dev.legacyconsole.client.input;

import static org.junit.Assert.*;

import org.junit.Test;

public class InputMathTest {
  @Test
  public void sprintBlocksKeyboardAndAnalogStrafing() {
    assertEquals(0, InputMath.strafe(1, true, true), 0);
    assertEquals(0, InputMath.strafe(-.67f, true, true), 0);
    assertEquals(.7f, InputMath.strafe(.7f, false, true), 0);
  }

  @Test
  public void movementOptionCanBeDisabled() {
    assertEquals(-1, InputMath.strafe(-1, true, false), 0);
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
