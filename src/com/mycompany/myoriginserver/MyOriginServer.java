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

  public static void main(String[] args) {

    Logger logger = LoggerFactory.getLogger(MyOriginServer.class);

    Path pubDir = Paths.get(args[0]);

    String inetAddr = args[1];
    int inetPort = Integer.parseInt(args[2]);

    ChannelHandler exceptionHandler = new MyExceptionHandler();

    Router router = new MyRouter(pubDir);
    router.buildRouterTable();

    Dispatcher dispatcher = new MyDispatcher(router);

    ChannelInitializer<SocketChannel> channelInitializer = new ChannelInitializer<SocketChannel>() {

      @Override
      public void initChannel(SocketChannel socketChannel) {

        Http2FrameCodec http2FrameCodec = Http2FrameCodecBuilder.forServer().build();

        Http2MultiplexHandler http2MultiplexHandler = new Http2MultiplexHandler(dispatcher);

        socketChannel.pipeline().addLast(http2FrameCodec, exceptionHandler, http2MultiplexHandler);

      }

    };

    EventLoopGroup eventLoopGroup = new MultiThreadIoEventLoopGroup(EpollIoHandler.newFactory());

    Thread shutdownHook = new Thread() {

      @Override
      public void run() {

        if (!eventLoopGroup.isShuttingDown()) {

          logger.info("Gracefully shutting down the server");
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
      logger.info("Started the server");

      channelFuture.channel().closeFuture().sync();

    } catch (Exception e) {

      logger.error(e.getMessage(), e);

    }

    logger.info("Gracefully shutting down the server");
    eventLoopGroup.shutdownGracefully();

  }

}

