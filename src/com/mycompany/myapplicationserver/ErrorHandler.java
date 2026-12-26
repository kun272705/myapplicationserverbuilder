package com.mycompany.myapplicationserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public abstract class ErrorHandler extends ChannelInboundHandlerAdapter {

  public abstract void handleError(ChannelHandlerContext ctx, Object msg, int status);

}

