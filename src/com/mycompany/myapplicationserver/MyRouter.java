package com.mycompany.myapplicationserver;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.Files;
import java.nio.file.FileVisitor;
import java.nio.file.FileVisitResult;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;

public class MyRouter {

  private Logger logger = LoggerFactory.getLogger(MyRouter.class);

  private HashMap<Path, ChannelHandler> routerTable;

  public void buildRouterTable(Path pubDir) {

    routerTable = new HashMap<Path, ChannelHandler>();

    FileVisitor<Path> fileVisitor = new SimpleFileVisitor<Path>() {

      @Override
      public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {

        Path path2 = pubDir.relativize(path);

        Path path3 = Path.of("/").resolve(path2);

        try {

          ChannelHandler handler = newHandlerInstance(path);

          routerTable.put(path3, handler);

          logger.info("Loaded the handler {} {}", path3, handler);

        } catch (Exception e) {

          logger.warn("Unable to load the handler {}", path3, e);

        }

        return FileVisitResult.CONTINUE;

      }

    };

    try {

      Files.walkFileTree(pubDir, fileVisitor);

      logger.info("Walked the tree {}", pubDir);

    } catch (Exception e) {

      logger.warn("Unable to walk the tree {}", pubDir, e);

    }

  }

  public ChannelHandler newHandlerInstance(Path path) throws Exception {

    ChannelHandler handler;

    if (path.toString().endsWith(".jar")) {

      URL[] urls = { path.toUri().toURL() };

      ClassLoader loader = URLClassLoader.newInstance(urls);

      Class<?> clazz = loader.loadClass("MyChannelHandler");

      handler = (ChannelHandler) clazz.getConstructor().newInstance();

    } else {

      handler = new MyFileHandler(path);

    }

    return handler;

  }

  public ChannelHandler route(String path) {

    Path path2 = Path.of(path);

    Path path3 = path2.normalize();

    ChannelHandler handler = null;

    boolean _isFound = false;

    if (path.endsWith("/")) {

      _isFound =
        (handler = routerTable.get(path3.resolve("index.html"))) != null ||
        (handler = routerTable.get(path3.resolve("index.jar"))) != null
      ;

    } else {

      _isFound =
        (handler = routerTable.get(path3)) != null ||
        (handler = routerTable.get(Path.of(path3.toString().replaceFirst("\\.[^\\.]+$", "") + ".jar"))) != null ||
        (handler = routerTable.get(path3.resolve("index.html"))) != null ||
        (handler = routerTable.get(path3.resolve("index.jar"))) != null ||
        (handler = routerTable.get(path3.resolveSibling("default.jar"))) != null
      ;

    }

    return handler;

  }

}

