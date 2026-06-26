<template>
    <footer class="bg-white mt-5 dark:bg-gray-800">
        <div class="w-full mx-auto max-w-screen-xl py-6 px-4 md:flex md:items-center md:justify-between">
            <span class="text-sm text-gray-500 sm:text-center dark:text-gray-400">
                &copy; {{ year }} <a href="/" class="hover:underline">Weblog</a>&trade;. All Rights Reserved.
            </span>
            <ul class="flex flex-wrap items-center mt-3 text-sm font-medium text-gray-500 dark:text-gray-400 sm:mt-0">
                <li>
                    Provided by&nbsp;<a href="/" class="hover:underline">{{ author }}</a>
                </li>
            </ul>
        </div>
        <!-- 公众号 / 网址 -->
        <div class="w-full mx-auto max-w-screen-xl pb-6 px-4 text-center text-sm text-gray-400 dark:text-gray-500">
            公众号：{{ wechat }}&nbsp;&nbsp;&nbsp;&nbsp;网址：{{ website }}
        </div>
    </footer>
</template>

<script setup>
import { ref } from 'vue'

const year = new Date().getFullYear()
const author = 'Hanxcode'
const wechat = 'Hanxcode的博客'
const website = 'www.hanxcode.com'
</script>
