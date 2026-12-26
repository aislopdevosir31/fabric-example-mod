package com.example.client.setting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Numeric slider setting clamped to [min, max] and snapped to a step increment.
 */
public class NumberSetting extends Setting<Double> {
	private final double min;
	private final double max;
	private final double step;

	public NumberSetting(String name, String description, double defaultValue, double min, double max, double step) {
		super(name, description, defaultValue);
		if (min >= max) {
			throw new IllegalArgumentException("min must be less than max");
		}
		if (step <= 0.0) {
			throw new IllegalArgumentException("step must be positive");
		}
		this.min = min;
		this.max = max;
		this.step = step;
		setValue(defaultValue);
	}

	public double getMin() {
		return min;
	}

	public double getMax() {
		return max;
	}

	public double getStep() {
		return step;
	}

	@Override
	public void setValue(Double value) {
		double clamped = Math.max(min, Math.min(max, value));
		double snapped = Math.round((clamped - min) / step) * step + min;
		snapped = Math.max(min, Math.min(max, snapped));
		BigDecimal rounded = BigDecimal.valueOf(snapped).setScale(decimalPlaces(), RoundingMode.HALF_UP);
		super.setValue(rounded.doubleValue());
	}

	public double getDoubleValue() {
		return value;
	}

	public float getFloatValue() {
		return value.floatValue();
	}

	public int getIntValue() {
		return value.intValue();
	}

	public double getPercentage() {
		return (value - min) / (max - min);
	}

	public void setFromPercentage(double percentage) {
		double p = Math.max(0.0, Math.min(1.0, percentage));
		setValue(min + (max - min) * p);
	}

	public String getFormattedValue() {
		int decimals = decimalPlaces();
		if (decimals == 0) {
			return String.valueOf(getIntValue());
		}
		return String.format(Locale.ROOT, "%." + decimals + "f", value);
	}

	private int decimalPlaces() {
		BigDecimal bd = BigDecimal.valueOf(step).stripTrailingZeros();
		return Math.max(0, bd.scale());
	}
}
