package com.mycompany.myoriginserver;

import java.nio.file.Path;

import io.netty.channel.ChannelDuplexHandler;

public abstract class Dispatcher extends ChannelDuplexHandler {

  public abstract void dispatch(Path path);

}

