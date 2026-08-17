package app.smartremote.timer.ir;

/** Panasonic 216-bit full-state protocol (JKE-compatible baseline). */
public final class PanasonicProtocol implements AcProtocol {
    private final String model;
    public PanasonicProtocol(){this("JKE");}
    public PanasonicProtocol(String model){this.model=model;}
    @Override public String getId(){return "PANASONIC_AC_216_"+model;}
    @Override public String getDescription(){return "Panasonic 216-bit / "+model;}
    @Override public IrFrame encode(AcState state){
        int[] seed={0x02,0x20,0xE0,0x04,0,0,0,0x06,0x02,0x20,0xE0,0x04,0,0,0,0x80,0,0,0,0x0E,0xE0,0,0,0x81,0,0,0};
        byte[] raw=new byte[27];for(int i=0;i<raw.length;i++)raw[i]=(byte)seed[i];
        applyModel(raw);
        raw[13]=(byte)((raw[13]&0x8E)|(state.power?1:0)|(mode(state.mode)<<4));
        int c=Math.max(16,Math.min(30,Math.round(state.temperatureC)));
        raw[14]=(byte)((raw[14]&0xC1)|(c<<1));
        raw[16]=(byte)(((fan(state.fan)+3)<<4)|(state.swingVertical?0x0F:0x03));
        if(state.quiet)raw[21]|=0x01;
        if(state.turbo&&!state.quiet)raw[21]|=0x20;
        int sum=0xF4;for(int i=0;i<26;i++)sum=(sum+(raw[i]&0xFF))&0xFF;raw[26]=(byte)sum;
        PulseBuilder p=new PulseBuilder();append(p,raw,0,8,10000);append(p,raw,8,19,100000);
        return new IrFrame(getId(),36700,p.build(),raw);
    }
    private void applyModel(byte[] raw){
        raw[13]&=(byte)0xF0;raw[17]=0;raw[21]&=(byte)0xEF;raw[23]=(byte)0x81;raw[25]=0;
        if("LKE".equals(model)){raw[13]|=0x02;raw[17]=0x06;}
        else if("DKE".equals(model)){raw[23]=0x01;raw[25]=0x06;}
        else if("NKE".equals(model)){raw[17]=0x06;}
        else if("CKP".equals(model)){raw[21]|=0x10;raw[23]=0x01;}
        else if("RKR".equals(model)){raw[13]|=0x08;raw[23]=(byte)0x89;}
    }
    private void append(PulseBuilder p,byte[] raw,int offset,int length,int gap){p.add(3456,1728);for(int i=offset;i<offset+length;i++)p.byteLsb(raw[i]&0xFF,432,1296,432);p.add(432,gap);}
    private int mode(AcState.Mode v){switch(v){case DRY:return 2;case COOL:return 3;case HEAT:return 4;case FAN_ONLY:return 6;default:return 0;}}
    private int fan(AcState.Fan v){switch(v){case LEVEL_1:return 0;case LEVEL_2:return 1;case LEVEL_3:return 2;case LEVEL_4:return 3;case LEVEL_5:return 4;default:return 7;}}
}
