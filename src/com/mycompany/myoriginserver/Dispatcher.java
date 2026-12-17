package com.mycompany.myoriginserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public abstract class Dispatcher extends ChannelInboundHandlerAdapter {

  public abstract void dispatch(ChannelHandlerContext ctx, String path) throws Exception;

}

