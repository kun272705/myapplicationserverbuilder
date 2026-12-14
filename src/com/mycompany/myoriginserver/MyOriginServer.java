package com.mycompany.myoriginserver;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.epoll.EpollIoHandler;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http2.Http2FrameCodec;
import io.netty.handler.codec.http2.Http2FrameCodecBuilder;
import io.netty.handler.codec.http2.Http2MultiplexHandler;

public class MyOriginServer {

  private static Logger logger = LoggerFactory.getLogger(MyOriginServer.class);

  public static void main(String[] args) {

    Path appRoot = Paths.get(args[0]);

    String inetAddr = args[1];
    int inetPort = Integer.parseInt(args[2]);

    Router router = new MyRouter(appRoot);
    router.buildRouterTable();

    ChannelInitializer<SocketChannel> channelInitializer = new ChannelInitializer<SocketChannel>() {

      @Override
      public void initChannel(SocketChannel socketChannel) {

        Http2FrameCodec http2FrameCodec = Http2FrameCodecBuilder.forServer().build();

        ChannelHandler channelHandler = new MyChannelHandler(router);
        Http2MultiplexHandler http2MultiplexHandler = new Http2MultiplexHandler(channelHandler);

        socketChannel.pipeline().addLast(http2FrameCodec, http2MultiplexHandler);

      }

    };

    EventLoopGroup eventLoopGroup = new MultiThreadIoEventLoopGroup(EpollIoHandler.newFactory());

    Thread shutdownHook = new Thread() {

      @Override
      public void run() {

        if (!eventLoopGroup.isShuttingDown()) {

          logger.warn("Gracefully shutting down the server");
          eventLoopGroup.shutdownGracefully();

        }

      }

    };

    Runtime.getRuntime().addShutdownHook(shutdownHook);

    ServerBootstrap serverBootstrap = new ServerBootstrap();
    serverBootstrap.childHandler(channelInitializer);
    serverBootstrap.group(eventLoopGroup).channel(EpollServerSocketChannel.class);

    try {

      ChannelFuture channelFuture = serverBootstrap.bind(inetAddr, inetPort).sync();
      logger.warn("Started the server");

      channelFuture.channel().closeFuture().sync();

    } catch (Exception e) {

      logger.error(e.getMessage(), e);

    }

    logger.warn("Gracefully shutting down the server");
    eventLoopGroup.shutdownGracefully();

  }

}

