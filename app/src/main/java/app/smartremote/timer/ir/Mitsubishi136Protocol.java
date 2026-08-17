package app.smartremote.timer.ir;

/** Mitsubishi Heavy 136-bit full-state protocol. */
public final class Mitsubishi136Protocol implements AcProtocol {
    @Override public String getId(){return "MITSUBISHI_136";}
    @Override public String getDescription(){return "Mitsubishi Heavy 136-bit";}
    @Override public IrFrame encode(AcState state){
        int[] seed={0x23,0xCB,0x26,0x21,0x00,0x40,0xC2,0xC7,0x04};
        byte[] raw=new byte[17];for(int i=0;i<seed.length;i++)raw[i]=(byte)seed[i];
        raw[5]=(byte)((raw[5]&0xBF)|(state.power?0x40:0));
        int temp=Math.max(17,Math.min(30,Math.round(state.temperatureC)))-16;
        raw[6]=(byte)((temp<<4)|mode(state.mode));
        raw[7]=(byte)((raw[7]&0x01)|(fan(state.fan)<<1)|((state.swingVertical?12:2)<<4));
        for(int i=0;i<6;i++)raw[11+i]=(byte)~raw[5+i];
        PulseBuilder p=new PulseBuilder().add(3324,1474);
        for(byte value:raw)p.byteLsb(value&0xFF,467,1137,351);
        p.add(467,100000);
        return new IrFrame(getId(),38000,p.build(),raw);
    }
    private int mode(AcState.Mode v){switch(v){case COOL:return 1;case HEAT:return 2;case DRY:return 5;case FAN_ONLY:return 0;default:return 3;}}
    private int fan(AcState.Fan v){switch(v){case LEVEL_1:case QUIET:return 0;case LEVEL_2:return 1;case LEVEL_3:return 2;case LEVEL_4:case LEVEL_5:return 3;default:return 2;}}
}
