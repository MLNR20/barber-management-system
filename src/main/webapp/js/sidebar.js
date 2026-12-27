/*
 * Reusable sidebar. On each page add <div id="app-sidebar" data-active="barbers"></div>
 * and load this script before flowbite.min.js. To add a page, add one entry to PAGES.
 */
(function () {
    const PAGES = [
        {key: 'barbers', label: 'Barbers', href: 'index.html',
            icon: 'M14.5 14.5 20 20M14.5 9.5 20 4M9 8.5l5.5 6M9 15.5l5.5-6M9 6a3 3 0 1 1-6 0 3 3 0 0 1 6 0Zm0 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z'},
        {key: 'customers', label: 'Customers', href: 'customers.html',
            icon: 'M16 19a6 6 0 0 0-12 0M13 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0Zm7 11a5 5 0 0 0-4-4.900M15 5.1a3 3 0 0 1 0 5.800'},
        {key: 'appointments', label: 'Appointments', href: 'appointments.html',
            icon: 'M7 4v3m10-3v3M4 10h16M5 6h14a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1Z'}
    ];

    const mount = document.getElementById('app-sidebar');
    const active = mount.dataset.active;

    const links = PAGES.map(function (page) {
        const current = page.key === active;
        return '<li><a href="' + page.href + '"' + (current ? ' aria-current="page"' : '')
                + ' class="flex items-center gap-3 rounded-lg p-2 '
                + (current ? 'bg-primary-50 text-primary-700' : 'text-gray-900 hover:bg-gray-100') + '">'
                + '<svg class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24" aria-hidden="true">'
                + '<path stroke-linecap="round" stroke-linejoin="round" d="' + page.icon + '"/></svg>'
                + '<span>' + page.label + '</span></a></li>';
    }).join('');

    mount.innerHTML =
            '<button data-drawer-target="sidebar" data-drawer-toggle="sidebar" aria-controls="sidebar" type="button"'
            + ' class="m-3 inline-flex rounded-lg p-2 text-gray-500 hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-gray-200 sm:hidden">'
            + '<span class="sr-only">Open sidebar</span>'
            + '<svg class="h-6 w-6" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" d="M4 6h16M4 12h16M4 18h16"/></svg>'
            + '</button>'
            + '<aside id="sidebar" class="fixed left-0 top-0 z-40 h-screen w-64 -translate-x-full border-r border-gray-200 bg-white transition-transform sm:translate-x-0" aria-label="Sidebar">'
            + '<div class="h-full overflow-y-auto px-3 py-4">'
            + '<a href="index.html" class="mb-5 flex items-center gap-3 px-2">'
            + '<img src="images/icon.svg" class="h-8 w-8" alt="">'
            + '<span class="text-lg font-semibold text-gray-900">Supremo Barber Shop</span></a>'
            + '<ul class="space-y-2 font-medium">' + links + '</ul></div></aside>';
})();
