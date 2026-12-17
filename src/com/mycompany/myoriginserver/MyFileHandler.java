package com.mycompany.myoriginserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandler.Sharable;

@Sharable
public class MyFileHandler extends ChannelInboundHandlerAdapter {

  private static Logger logger = LoggerFactory.getLogger(MyFileHandler.class);

  public MyFileHandler(Path path) {

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

  }

}

