/*
 * Copyright (C) 2026 Project Infinity X
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.incallui.contactgrid;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;

/** ImageView that clips its content into either a circle or a scalloped cookie outline. */
public class ShapedAvatarImageView extends AppCompatImageView {

  public enum Shape {
    CIRCLE,
    COOKIE
  }

  private static final int COOKIE_LOBES = 8;
  private static final float COOKIE_AMPLITUDE = 0.07f;
  private static final int COOKIE_STEPS = 180;

  private Shape shape = Shape.CIRCLE;
  private final Path clipPath = new Path();

  public ShapedAvatarImageView(@NonNull Context context) {
    this(context, null);
  }

  public ShapedAvatarImageView(@NonNull Context context, @Nullable AttributeSet attrs) {
    this(context, attrs, 0);
  }

  public ShapedAvatarImageView(
      @NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
    super(context, attrs, defStyleAttr);
    setScaleType(ScaleType.CENTER_CROP);
    updateOutlineProvider();
  }

  /** Sets the clipping shape for the avatar and refreshes the outline. */
  public void setShape(@NonNull Shape shape) {
    if (this.shape != shape) {
      this.shape = shape;
      updateOutlineProvider();
      rebuildClipPath(getWidth(), getHeight());
      invalidate();
    }
  }

  private void updateOutlineProvider() {
    if (shape == Shape.CIRCLE) {
      setOutlineProvider(
          new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
              outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
          });
      setClipToOutline(true);
    } else {
      setClipToOutline(false);
      setOutlineProvider(ViewOutlineProvider.BACKGROUND);
    }
  }

  @Override
  protected void onSizeChanged(int w, int h, int oldw, int oldh) {
    super.onSizeChanged(w, h, oldw, oldh);
    rebuildClipPath(w, h);
  }

  private void rebuildClipPath(int w, int h) {
    clipPath.reset();
    if (w <= 0 || h <= 0) {
      return;
    }

    if (shape == Shape.CIRCLE) {
      clipPath.addOval(0, 0, w, h, Path.Direction.CW);
      return;
    }

    float cx = w / 2f;
    float cy = h / 2f;
    float maxRadius = Math.min(w, h) / 2f;
    float baseRadius = maxRadius / (1f + COOKIE_AMPLITUDE);

    for (int i = 0; i <= COOKIE_STEPS; i++) {
      double theta = (2.0 * Math.PI * i) / COOKIE_STEPS;
      double r = baseRadius * (1.0 + COOKIE_AMPLITUDE * Math.cos(COOKIE_LOBES * theta));
      float x = (float) (cx + r * Math.cos(theta));
      float y = (float) (cy + r * Math.sin(theta));
      if (i == 0) {
        clipPath.moveTo(x, y);
      } else {
        clipPath.lineTo(x, y);
      }
    }
    clipPath.close();
  }

  @Override
  protected void onDraw(Canvas canvas) {
    if (shape == Shape.COOKIE && !clipPath.isEmpty()) {
      int saveCount = canvas.save();
      canvas.clipPath(clipPath);
      super.onDraw(canvas);
      canvas.restoreToCount(saveCount);
      return;
    }
    super.onDraw(canvas);
  }
}
