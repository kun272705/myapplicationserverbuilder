package com.mycompany.myappserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.HttpServerUpgradeHandler;
import io.netty.handler.codec.http.HttpServerUpgradeHandler.UpgradeCodec;
import io.netty.handler.codec.http.HttpServerUpgradeHandler.UpgradeCodecFactory;
import io.netty.handler.codec.http2.Http2CodecUtil;
import io.netty.handler.codec.http2.Http2FrameCodec;
import io.netty.handler.codec.http2.Http2FrameCodecBuilder;
import io.netty.handler.codec.http2.Http2MultiplexHandler;
import io.netty.handler.codec.http2.Http2ServerUpgradeCodec;
import io.netty.util.AsciiString;

public class MyChannelInitializer extends ChannelInitializer<SocketChannel> {

  static Logger logger = LoggerFactory.getLogger(MyChannelInitializer.class);

  UpgradeCodecFactory upgradeCodecFactory;

  public MyChannelInitializer(Router router) {

    upgradeCodecFactory = new UpgradeCodecFactory() {

      public UpgradeCodec newUpgradeCodec(CharSequence protocol) {

        if (AsciiString.contentEquals(Http2CodecUtil.HTTP_UPGRADE_PROTOCOL_NAME, protocol)) {

          Http2FrameCodec http2FrameCodec = Http2FrameCodecBuilder.forServer().build();

          Http2MultiplexHandler http2MultiplexHandler = new Http2MultiplexHandler(new MyChannelHandler(router));

          Http2ServerUpgradeCodec http2ServerUpgradeCodec = new Http2ServerUpgradeCodec(http2FrameCodec, http2MultiplexHandler);

          return http2ServerUpgradeCodec;

        } else {

          return null;

        }

      }

    };

  }

  @Override
  public void initChannel(SocketChannel socketChannel) throws Exception {

    HttpServerCodec httpServerCodec = new HttpServerCodec();

    HttpServerUpgradeHandler httpServerUpgradeHandler = new HttpServerUpgradeHandler(httpServerCodec, upgradeCodecFactory);

    socketChannel.pipeline().addLast(httpServerCodec, httpServerUpgradeHandler);

  }

}

