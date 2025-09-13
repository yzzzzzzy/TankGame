# 坦克大战

## 简介

本项目是一个JAVA开发的双人局域网联机对战坦克游戏，支持两个玩家通过局域网联机进行实时对战。游戏中，玩家可以控制坦克进行移动和射击，与其他玩家进行互动。

## 开发环境

\- JDK版本: openjdk-22

\- 开发工具: IntelliJ IDEA

## 项目结构

共7个类和两个资源文件夹，/img存放图片资源，/mus存放音频资源

.gitignore .idea/ .gitignore material_theme_project_new.xml misc.xml modules.xml workspace.xml ceshi.iml img/ mus/ src/ Bullet.java // 子弹实现 DrawCircle.java // 主要的界面绘制和界面逻辑 GameServer.java // 游戏服务器，游戏的主要逻辑实现 MapDrawer.java // 地图绘制 musicStuff.java // 音乐播放 Obstacle.java // 障碍物实现 Tank.java // 坦克实现 

## 功能特点

\- 支持多人在线对战

\- 实时网络通信

\- 坦克移动和射击功能

\- 地图和障碍物设计

## 快速开始

1. 确保安装了JDK 22。
2. 克隆项目到本地。
3. 使用IntelliJ IDEA打开项目。
4. 运行`GameServer.java`启动游戏服务器。
5. 运行`DrawCircle.java`连接到游戏服务器并开始游戏。（记得修改ip地址）

## 贡献指南

欢迎对本项目进行贡献！如果您有任何改进意见或功能添加，请提交Pull Request或创建Issue。

## 许可证

[MIT](LICENSE)