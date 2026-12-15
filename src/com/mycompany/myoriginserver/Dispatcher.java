package com.mycompany.myoriginserver;

import java.nio.file.Path;

import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandlerContext;

public abstract class Dispatcher extends ChannelInboundHandlerAdapter {

  public abstract void dispatch(ChannelHandlerContext ctx, Path path);

}

