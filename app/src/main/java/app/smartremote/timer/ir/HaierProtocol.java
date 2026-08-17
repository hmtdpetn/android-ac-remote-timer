package app.smartremote.timer.ir;

/** Haier HSU07/HEA03 72-bit protocol. */
public final class HaierProtocol implements AcProtocol {
    @Override public String getId(){return "HAIER_AC_72";}
    @Override public String getDescription(){return "Haier 72-bit / HSU07 family";}
    @Override public IrFrame encode(AcState state){
        byte[] raw=new byte[9];raw[0]=(byte)0xA5;
        int command=state.power?1:0;
        int temperature=Math.max(16,Math.min(30,Math.round(state.temperatureC)))-16;
        raw[1]=(byte)(command|(temperature<<4));
        raw[2]=(byte)(0x20|(state.swingVertical?0xC0:0));
        raw[4]=0x0C;
        raw[5]=(byte)(fan(state.fan)<<6);
        raw[6]=(byte)(mode(state.mode)<<5);
        raw[7]=(byte)(state.quiet?0x40:0);
        int sum=0;for(int i=0;i<8;i++)sum=(sum+(raw[i]&0xFF))&0xFF;raw[8]=(byte)sum;
        PulseBuilder p=new PulseBuilder().add(3000,3000).add(3000,4300);
        for(byte value:raw)p.byteMsb(value&0xFF,520,1650,650);
        p.add(520,150000);
        return new IrFrame(getId(),38000,p.build(),raw);
    }
    private int mode(AcState.Mode v){switch(v){case COOL:return 1;case DRY:return 2;case HEAT:return 3;case FAN_ONLY:return 4;default:return 0;}}
    private int fan(AcState.Fan v){switch(v){case LEVEL_1:return 3;case LEVEL_2:case LEVEL_3:return 2;case LEVEL_4:case LEVEL_5:return 1;default:return 0;}}
}
