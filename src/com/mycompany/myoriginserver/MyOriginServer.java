package com.mycompany.myoriginserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.epoll.EpollIoHandler;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http2.Http2FrameCodec;
import io.netty.handler.codec.http2.Http2FrameCodecBuilder;

import com.mycompany.myerrorhandler.ErrorHandler;
import com.mycompany.myerrorhandler.MyErrorHandler;

public class MyOriginServer {

  public static void main(String[] args) {

    Logger logger = LoggerFactory.getLogger(MyOriginServer.class);

    Path pubDir = Path.of(args[0]);

    String inetAddr = args[1];
    int inetPort = Integer.parseInt(args[2]);

    Router router = new MyRouter();
    router.buildRouterTable(pubDir);

    Dispatcher dispatcher = new MyDispatcher(router);

    ErrorHandler errorHandler = new MyErrorHandler();

    ChannelInitializer<SocketChannel> channelInitializer = new ChannelInitializer<SocketChannel>() {

      @Override
      public void initChannel(SocketChannel socketChannel) {

        Http2FrameCodec http2FrameCodec = Http2FrameCodecBuilder.forServer().build();

        ChannelPipeline channelPipeline = socketChannel.pipeline();
        channelPipeline.addLast("http2FrameCodec", http2FrameCodec);
        channelPipeline.addLast("dispatcher", dispatcher);
        channelPipeline.addLast("errorHandler", errorHandler);

      }

    };

    EventLoopGroup eventLoopGroup = new MultiThreadIoEventLoopGroup(EpollIoHandler.newFactory());

    Thread shutdownHook = new Thread() {

      @Override
      public void run() {

        if (!eventLoopGroup.isShuttingDown()) {

          logger.debug("Gracefully shutting down the server");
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
      logger.debug("Started the server");

      channelFuture.channel().closeFuture().sync();

    } catch (Exception e) {

      logger.error("Unable to start the server", e);

    }

    logger.debug("Gracefully shutting down the server");
    eventLoopGroup.shutdownGracefully();

  }

}

