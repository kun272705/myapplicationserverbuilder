package com.mycompany.myerrorhandler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http2.Http2FrameStream;

public abstract class ErrorHandler extends ChannelInboundHandlerAdapter {

  public abstract void handleError(ChannelHandlerContext ctx, Http2FrameStream stream, String code);

}

