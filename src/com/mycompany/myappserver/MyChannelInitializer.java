package com.mycompany.myappserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelInitializer;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.HttpServerUpgradeHandler;
import io.netty.handler.codec.http.HttpServerUpgradeHandler.UpgradeCodecFactory;
import io.netty.channel.socket.SocketChannel;

public class MyChannelInitializer extends ChannelInitializer<SocketChannel> {

  static Logger logger = LoggerFactory.getLogger(MyChannelInitializer.class);

  public MyChannelInitializer(String appRoot) {

  }

  @Override
  public void initChannel(SocketChannel socketChannel) throws Exception {

    HttpServerCodec httpServerCodec = new HttpServerCodec();

    UpgradeCodecFactory myUpgradeCodecFactory = new MyUpgradeCodecFactory();

    HttpServerUpgradeHandler httpServerUpgradeHandler = new HttpServerUpgradeHandler(httpServerCodec, myUpgradeCodecFactory);

    socketChannel.pipeline().addLast(httpServerCodec, httpServerUpgradeHandler);

  }

}

