package app.smartremote.timer.ir;

/** TCL 112-bit full-state protocol. */
public final class Tcl112Protocol implements AcProtocol {
    private final String model;
    public Tcl112Protocol(){this("TAC09CHSD");}
    public Tcl112Protocol(String model){this.model=model;}
    @Override public String getId() { return "TCL_112_"+model; }
    @Override public String getDescription() { return "TCL 112-bit / "+model; }

    @Override public IrFrame encode(AcState state) {
        int[] seed = new int[]{0x23,0xCB,0x26,0x01,0x00,0x24,0x03,0x07,0x40,0,0,0,0,0x03};
        byte[] raw = new byte[14]; for(int i=0;i<raw.length;i++)raw[i]=(byte)seed[i];
        raw[5]=(byte)((raw[5]&0x03)|(state.power?0x04:0)|(state.quiet?0x20:0)|(state.econo?0x80:0));
        raw[6]=(byte)(mode(state.mode)|(state.turbo?0x20:0));
        raw[7]=(byte)(31-Math.max(16,Math.min(31,Math.round(state.temperatureC))));
        raw[8]=(byte)(fan(state.fan)|((state.swingVertical?7:0)<<3));
        raw[12]=(byte)((state.swingHorizontal?0x08:0)|("TAC09CHSD".equals(model)?0x80:0));
        int sum=0;for(int i=0;i<13;i++)sum=(sum+(raw[i]&0xFF))&0xFF;raw[13]=(byte)sum;
        PulseBuilder p=new PulseBuilder().add(3000,1650);
        for(byte value:raw)p.byteLsb(value&0xFF,500,1050,325);
        p.add(500,100000);
        return new IrFrame(getId(),38000,p.build(),raw);
    }
    private int mode(AcState.Mode v){switch(v){case HEAT:return 1;case DRY:return 2;case COOL:return 3;case FAN_ONLY:return 7;default:return 8;}}
    private int fan(AcState.Fan v){switch(v){case LEVEL_1:return 1;case LEVEL_2:return 2;case LEVEL_3:return 3;case LEVEL_4:case LEVEL_5:return 5;default:return 0;}}
}
