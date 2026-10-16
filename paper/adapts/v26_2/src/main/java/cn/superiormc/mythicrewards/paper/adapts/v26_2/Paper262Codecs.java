package cn.superiormc.mythicrewards.paper.adapts.v26_2;

import cn.superiormc.mythicrewards.paper.adapts.ComponentCodecRegistry;
import cn.superiormc.mythicrewards.paper.adapts.VersionCodecs;

public class Paper262Codecs implements VersionCodecs {

    @Override
    public void registerCodecs(ComponentCodecRegistry registry) {
        registry.register(new SulfurCubeContentCodec());
    }

}
