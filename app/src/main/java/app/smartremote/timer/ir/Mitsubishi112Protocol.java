package app.smartremote.timer.ir;

/** Mitsubishi Electric 112-bit full-state protocol. */
public final class Mitsubishi112Protocol implements AcProtocol {
    @Override public String getId(){return "MITSUBISHI_112";}
    @Override public String getDescription(){return "Mitsubishi Electric 112-bit";}
    @Override public IrFrame encode(AcState state){
        int[] seed={0x23,0xCB,0x26,0x01,0x00,0x24,0x03,0x0B,0x10,0,0,0,0x30,0};
        byte[] raw=new byte[14];for(int i=0;i<raw.length;i++)raw[i]=(byte)seed[i];
        raw[5]=(byte)((raw[5]&0xFB)|(state.power?0x04:0));
        raw[6]=(byte)((raw[6]&0xF8)|mode(state.mode));
        int temp=Math.max(16,Math.min(31,Math.round(state.temperatureC)));
        raw[7]=(byte)((raw[7]&0xF0)|(31-temp));
        raw[8]=(byte)(fan(state.fan)|((state.swingVertical?7:3)<<3));
        raw[12]=(byte)((raw[12]&0xC3)|((state.swingHorizontal?12:3)<<2));
        int sum=0;for(int i=0;i<13;i++)sum=(sum+(raw[i]&0xFF))&0xFF;raw[13]=(byte)sum;
        PulseBuilder p=new PulseBuilder().add(3450,1696);
        for(byte value:raw)p.byteLsb(value&0xFF,450,1250,385);
        p.add(450,100000);
        return new IrFrame(getId(),38000,p.build(),raw);
    }
    private int mode(AcState.Mode v){switch(v){case HEAT:return 1;case DRY:return 2;case COOL:return 3;default:return 7;}}
    private int fan(AcState.Fan v){switch(v){case LEVEL_1:case QUIET:return 2;case LEVEL_2:return 3;case LEVEL_3:return 5;case LEVEL_4:case LEVEL_5:return 0;default:return 5;}}
}
