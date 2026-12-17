package com.mycompany.myfilehandler;

import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandler.Sharable;

@Sharable
public class MyFileHandler extends ChannelInboundHandlerAdapter {

  private static Logger logger = LoggerFactory.getLogger(MyFileHandler.class);

  public MyFileHandler(Path path) throws Exception {

    String ContentType = URLConnection.guessContentTypeFromName(path.toString());

    byte[] bytes = Files.readAllBytes(path);

    long ContentLength = bytes.length;

    MessageDigest md = MessageDigest.getInstance("SHA-256");
    byte[] hashCode = md.digest(bytes);

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

  }

}

