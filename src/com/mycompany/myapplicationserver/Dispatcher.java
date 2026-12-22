package com.mycompany.myapplicationserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public abstract class Dispatcher extends ChannelInboundHandlerAdapter {

  public abstract void dispatch(ChannelHandlerContext ctx, Object msg, String path);

}

