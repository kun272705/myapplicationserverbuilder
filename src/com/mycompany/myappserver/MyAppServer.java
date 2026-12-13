package com.mycompany.myappserver;

import java.nio.file.Paths;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.epoll.EpollIoHandler;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;

public class MyAppServer {

  static Logger logger = LoggerFactory.getLogger(MyAppServer.class);

  public static void main(String[] args) {

    Path appRoot = Paths.get(args[0]);

    String inetAddr = args[1];
    int inetPort = Integer.parseInt(args[2]);

    Router router = new MyRouter(appRoot);
    router.buildRouterTable();

    ChannelInitializer<?> channelInitializer = new MyChannelInitializer(router);

    EventLoopGroup eventLoopGroup = new MultiThreadIoEventLoopGroup(EpollIoHandler.newFactory());

    Runtime.getRuntime().addShutdownHook(new Thread() {

      @Override
      public void run() {

        if (!eventLoopGroup.isShuttingDown()) {

          logger.info("Gracefully shutting down MyAppServer");
          eventLoopGroup.shutdownGracefully();

        }

      }

    });

    ServerBootstrap serverBootstrap = new ServerBootstrap();
    serverBootstrap.childHandler(channelInitializer);
    serverBootstrap.group(eventLoopGroup).channel(EpollServerSocketChannel.class);

    try {

      ChannelFuture channelFuture = serverBootstrap.bind(inetAddr, inetPort).sync();
      logger.info("Started MyAppServer");

      channelFuture.channel().closeFuture().sync();

    } catch (Exception e) {

      logger.error(e.getMessage(), e);

    }

    logger.info("Gracefully shutting down MyAppServer");
    eventLoopGroup.shutdownGracefully();

  }

}

