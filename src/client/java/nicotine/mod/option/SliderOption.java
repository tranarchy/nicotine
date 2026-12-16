package nicotine.mod.option;

public class SliderOption extends ModOption {
    public float value;
    public float low;
    public float high;
    public boolean real;

    public SliderOption(String name, float value, float low, float high, boolean real) {
        super(name);

        this.value = value;
        this.low = low;
        this.high = high;
        this.real = real;
    }

    public SliderOption(String name, float value, float low, float high) {
        super(name);

        this.value = value;
        this.low = low;
        this.high = high;
        this.real = false;
    }

    public void setValue(float value) {
        this.value = value;
    }
}
