package com.mycompany.myoriginserver;

import java.nio.file.Path;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;

public abstract class Dispatcher extends ChannelDuplexHandler {

  public abstract void dispatch(ChannelHandlerContext ctx, Path path);

}

