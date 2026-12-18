package com.mycompany.myoriginserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http2.Http2FrameStream;

public abstract class Dispatcher extends ChannelInboundHandlerAdapter {

  public abstract void dispatch(ChannelHandlerContext ctx, Http2FrameStream stream, String path) throws Exception;

}

