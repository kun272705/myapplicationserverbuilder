package com.mycompany.myoriginserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandler.Sharable;

@Sharable
public class MyResourceHandler extends ChannelInboundHandlerAdapter {

  private static Logger logger = LoggerFactory.getLogger(MyResourceHandler.class);

  public MyResourceHandler() {

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

    ctx.fireChannelRead(msg);

  }

}

