document.addEventListener("DOMContentLoaded", function () {
    
    const alerts = document.querySelectorAll('[id$="-alert"]');

    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.transition = "opacity 0.5s ease, transform 0.5s ease";
            alert.style.opacity = "0";
            alert.style.transform = "translateY(-20px)";

            setTimeout(() => alert.remove(), 500);
        }, 5000);
    }); // ✅ FIXED (closed properly)


    const currentPath = window.location.pathname.replace(/\/$/, "");

    document.querySelectorAll('.sidebar-link').forEach(link => {
        const linkPath = new URL(link.href).pathname.replace(/\/$/, "");

        if (currentPath === linkPath || currentPath.startsWith(linkPath + "/")) {

            link.classList.remove('text-slate-400');

            link.classList.add(
                'text-blue-400',
                'bg-blue-500/5',
                'border-l-4',
                'border-blue-500',
                'font-bold'
            );
        }
    });

});


document.addEventListener('DOMContentLoaded', function() {
    const mobileToggle = document.getElementById('mobile-toggle');
    const mobileClose = document.getElementById('mobile-close');
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebar-overlay');

    // Single function to handle "Close"
    function closeSidebar() {
        sidebar.classList.add('-translate-x-full');
        overlay.classList.add('hidden');
        document.body.classList.remove('overflow-hidden');
    }

    // Single function to handle "Open"
    function openSidebar() {
        sidebar.classList.remove('-translate-x-full');
        overlay.classList.remove('hidden');
        document.body.classList.add('overflow-hidden');
    }

    // Toggle function for the hamburger
    if(mobileToggle) {
        mobileToggle.addEventListener('click', function(e) {
            e.stopPropagation();
            openSidebar();
        });
    }

    // Explicit Close for the X button
    if(mobileClose) {
        mobileClose.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            closeSidebar();
        });
    }

    // Close when clicking the dark overlay
    if(overlay) {
        overlay.addEventListener('click', closeSidebar);
    }
});