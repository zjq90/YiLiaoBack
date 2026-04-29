(function() {
    var menuConfig = [
        {
            title: '首页',
            items: [
                { icon: 'bi-speedometer2', text: '仪表盘', href: 'index.html' }
            ]
        },
        {
            title: '系统管理',
            items: [
                { icon: 'bi-person-circle', text: '管理员管理', href: 'pages/system/admin.html' }
            ]
        },
        {
            title: '商品管理',
            items: [
                { icon: 'bi-folder', text: '分类管理', href: 'pages/product/category.html' },
                { icon: 'bi-box-seam', text: '商品管理', href: 'pages/product/product.html' }
            ]
        },
        {
            title: '文章管理',
            items: [
                { icon: 'bi-folder', text: '文章分类', href: 'pages/article/category.html' },
                { icon: 'bi-file-earmark-text', text: '文章列表', href: 'pages/article/article.html' },
                { icon: 'bi-cloud-upload', text: '文件上传', href: 'pages/upload/file.html' },
                { icon: 'bi-image', text: '图片上传', href: 'pages/upload/image.html' }
            ]
        },
        {
            title: '交易统计',
            items: [
                { icon: 'bi-receipt', text: '交易数据', href: 'pages/order/list.html' },
                { icon: 'bi-bar-chart', text: '交易概览', href: 'pages/order/overview.html' },
                { icon: 'bi-graph-up-arrow', text: '交易趋势', href: 'pages/order/trend.html' }
            ]
        },
        {
            title: '营销活动',
            items: [
                { icon: 'bi-lightning-charge', text: '秒杀商品', href: 'pages/promotion/seckill.html' },
                { icon: 'bi-hand-thumbs-down', text: '砍价商品', href: 'pages/promotion/bargain.html' }
            ]
        },
        {
            title: '会员管理',
            items: [
                { icon: 'bi-collection', text: '分组管理', href: 'pages/member/group.html' },
                { icon: 'bi-tags', text: '标签管理', href: 'pages/member/tag.html' },
                { icon: 'bi-award', text: '等级管理', href: 'pages/member/level.html' },
                { icon: 'bi-people', text: '会员列表', href: 'pages/customer/customer.html' },
                { icon: 'bi-coin', text: '积分操作', href: 'pages/member/points.html' },
                { icon: 'bi-journal-text', text: '账户流水', href: 'pages/member/transaction.html' },
                { icon: 'bi-gear', text: '提现配置', href: 'pages/member/withdrawal-config.html' },
                { icon: 'bi-gift', text: '奖励配置', href: 'pages/member/reward-config.html' },
                { icon: 'bi-share', text: '推广人管理', href: 'pages/member/referrer.html' }
            ]
        },
        {
            title: '供应商管理',
            items: [
                { icon: 'bi-building', text: '供应商列表', href: 'pages/supplier/list.html' },
                { icon: 'bi-pie-chart', text: '供应商分析', href: 'pages/supplier/analysis.html' },
                { icon: 'bi-calculator', text: '供应商结算', href: 'pages/supplier/settlement.html' }
            ]
        },
        {
            title: '分销管理',
            items: [
                { icon: 'bi-person-badge', text: '分销员列表', href: 'pages/distributor/list.html' },
                { icon: 'bi-share-fill', text: '推广人管理', href: 'pages/distributor/promoter.html' },
                { icon: 'bi-sliders', text: '分销配置', href: 'pages/distributor/config.html' }
            ]
        },
        {
            title: '客户管理',
            items: [
                { icon: 'bi-people', text: '客户列表', href: 'pages/customer/customer.html' },
                { icon: 'bi-wallet2', text: '提现审核', href: 'pages/customer/withdrawal.html' }
            ]
        }
    ];

    function renderSidebar() {
        var currentPath = window.location.pathname;
        var contextPath = '';
        
        if (typeof YiliaoAdmin !== 'undefined' && YiliaoAdmin.contextPath) {
            contextPath = YiliaoAdmin.contextPath;
        }
        
        if (contextPath && contextPath !== '/' && currentPath.indexOf(contextPath) === 0) {
            currentPath = currentPath.substring(contextPath.length);
        }
        
        if (currentPath.charAt(0) === '/') {
            currentPath = currentPath.substring(1);
        }
        
        if (currentPath === '') {
            currentPath = 'index.html';
        }
        
        var pathParts = currentPath.split('/');
        var depth = pathParts.length - 1;
        
        var prefix = '';
        for (var i = 0; i < depth; i++) {
            prefix += '../';
        }
        
        var sidebar = document.getElementById('sidebar');
        if (!sidebar) {
            console.warn('Sidebar element not found');
            return;
        }
        
        var sidebarBody = sidebar.querySelector('.sidebar-body');
        if (!sidebarBody) {
            console.warn('Sidebar body element not found');
            return;
        }
        
        var html = '';
        
        for (var s = 0; s < menuConfig.length; s++) {
            var section = menuConfig[s];
            html += '<div class="nav-section">';
            html += '<div class="nav-section-title">' + section.title + '</div>';
            
            for (var i = 0; i < section.items.length; i++) {
                var item = section.items[i];
                var itemPath = item.href;
                var fullHref = prefix + itemPath;
                
                var isActive = false;
                
                var normalizedCurrent = currentPath.replace(/\.html$/, '');
                var normalizedItem = itemPath.replace(/\.html$/, '');
                
                if (normalizedCurrent === normalizedItem) {
                    isActive = true;
                }
                
                var activeClass = isActive ? ' active' : '';
                
                html += '<a href="' + fullHref + '" class="nav-link' + activeClass + '">';
                html += '<i class="bi ' + item.icon + '"></i>';
                html += '<span>' + item.text + '</span>';
                html += '</a>';
            }
            
            html += '</div>';
        }
        
        sidebarBody.innerHTML = html;
    }

    if (typeof YiliaoAdmin === 'undefined') {
        window.YiliaoAdmin = {};
    }
    
    YiliaoAdmin.menuConfig = menuConfig;
    YiliaoAdmin.renderSidebar = renderSidebar;
    
    document.addEventListener('DOMContentLoaded', function() {
        setTimeout(function() {
            renderSidebar();
        }, 10);
    });
})();
