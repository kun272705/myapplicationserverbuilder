package com.mycompany.myoriginserver;

import java.nio.file.Path;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public abstract class Dispatcher extends ChannelInboundHandlerAdapter {

  public abstract void dispatch(ChannelHandlerContext ctx, Path path) throws Exception;

}

