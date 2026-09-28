from http.server import SimpleHTTPRequestHandler, HTTPServer
from urllib.parse import urlparse

class SPAHandler(SimpleHTTPRequestHandler):

    def do_GET(self):
        path = urlparse(self.path).path

        if path == "/oauth/callback":
            self.path = "/index.html"

        super().do_GET()


server = HTTPServer(("localhost", 8000), SPAHandler)

print("Serving at http://localhost:8000")
server.serve_forever()