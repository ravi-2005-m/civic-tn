import LoginForm from '../components/LoginForm.jsx';
import Card from '../../../components/ui/Card.jsx';

export default function LoginPage() {
  return (
    <div className="mx-auto max-w-md px-4 py-12">
      <Card className="p-6">
        <LoginForm />
      </Card>
    </div>
  );
}
